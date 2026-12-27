param(
    [string]$JdkHome = $env:JAVA_HOME,
    [string]$AndroidSdk = $(if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { $env:ANDROID_SDK_ROOT }),
    [string]$OutApk = (Join-Path $PSScriptRoot "duckstep-duo-v1.0.0.apk"),
    [string]$Keystore = (Join-Path $PSScriptRoot "duckstep-debug.keystore"),
    [string]$KeyAlias = "duckstep",
    [string]$KeyPass = "duckstep123"
)

$ErrorActionPreference = "Stop"
$proj = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not $JdkHome -or -not (Test-Path (Join-Path $JdkHome "bin\javac.exe"))) {
    throw "JDK not found. Set JAVA_HOME or pass -JdkHome 'C:\path\to\jdk17'."
}
if (-not $AndroidSdk -or -not (Test-Path (Join-Path $AndroidSdk "build-tools\35.0.0\aapt2.exe"))) {
    throw "Android SDK (build-tools 35.0.0 & platforms/android-35) not found. Set ANDROID_HOME or pass -AndroidSdk 'C:\path\to\android-sdk'."
}

$build = Join-Path $proj "build"
$bt = Join-Path $AndroidSdk "build-tools\35.0.0"
$androidJar = Join-Path $AndroidSdk "platforms\android-35\android.jar"

$env:JAVA_HOME = $JdkHome
$env:PATH = "$JdkHome\bin;$env:PATH"

if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path "$build\res_flat", "$build\gen", "$build\classes", "$build\dex" | Out-Null

Write-Host "[1/5] Compiling resources (aapt2)..."
& "$bt\aapt2.exe" compile --dir "$proj\res" -o "$build\res_flat\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

& "$bt\aapt2.exe" link `
    -I $androidJar `
    --manifest "$proj\AndroidManifest.xml" `
    --java "$build\gen" `
    -o "$build\unaligned.apk" `
    "$build\res_flat\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

Write-Host "[2/5] Compiling Java sources (javac)..."
$javaFiles = @(Get-ChildItem -Recurse -Filter *.java "$proj\src", "$build\gen" | ForEach-Object { $_.FullName })
& "$JdkHome\bin\javac.exe" -encoding UTF-8 --release 11 -classpath $androidJar -d "$build\classes" $javaFiles
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

Write-Host "[3/5] Converting bytecode to DEX (d8)..."
& "$JdkHome\bin\jar.exe" cf "$build\classes.jar" -C "$build\classes" .
if ($LASTEXITCODE -ne 0) { throw "jar cf failed" }
& "$bt\d8.bat" --min-api 26 --lib $androidJar --output "$build\dex" "$build\classes.jar"
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Write-Host "[4/5] Packaging and aligning APK..."
Push-Location "$build\dex"
& "$JdkHome\bin\jar.exe" uf "$build\unaligned.apk" classes.dex
Pop-Location
if ($LASTEXITCODE -ne 0) { throw "jar uf failed" }

& "$bt\zipalign.exe" -f -p 4 "$build\unaligned.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

Write-Host "[5/5] Signing APK (apksigner v2/v3)..."
if (-not (Test-Path $Keystore)) {
    & "$JdkHome\bin\keytool.exe" -genkeypair -v `
        -keystore $Keystore -storepass $KeyPass -keypass $KeyPass `
        -alias $KeyAlias -keyalg RSA -keysize 2048 -validity 10000 `
        -dname "CN=DuckStepDuo, O=OpenSource, C=US"
    if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
}

& "$bt\apksigner.bat" sign `
    --ks $Keystore --ks-pass "pass:$KeyPass" --key-pass "pass:$KeyPass" --ks-key-alias $KeyAlias `
    --out $OutApk "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "apksigner sign failed" }

& "$bt\apksigner.bat" verify --verbose $OutApk
if ($LASTEXITCODE -ne 0) { throw "apksigner verify failed" }

Write-Host "BUILD OK -> $OutApk"
