#!/usr/bin/env bash
set -euo pipefail

PROJ_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

JDK_HOME="${JAVA_HOME:-}"
ANDROID_SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
OUT_APK="${PROJ_DIR}/duckstep-duo-v1.0.0.apk"
KEYSTORE="${PROJ_DIR}/duckstep-debug.keystore"
KEY_ALIAS="duckstep"
KEY_PASS="duckstep123"

while [[ $# -gt 0 ]]; do
    case "$1" in
        --jdk-home)    JDK_HOME="$2"; shift 2 ;;
        --android-sdk) ANDROID_SDK="$2"; shift 2 ;;
        --out-apk)     OUT_APK="$2"; shift 2 ;;
        --keystore)    KEYSTORE="$2"; shift 2 ;;
        --key-alias)   KEY_ALIAS="$2"; shift 2 ;;
        --key-pass)    KEY_PASS="$2"; shift 2 ;;
        -h|--help)
            echo "Usage: ./build.sh [--jdk-home PATH] [--android-sdk PATH] [--out-apk PATH] [--keystore PATH] [--key-alias ALIAS] [--key-pass PASS]"
            exit 0
            ;;
        *)
            echo "Unknown argument: $1" >&2
            exit 1
            ;;
    esac
done

if [[ -z "${JDK_HOME}" ]]; then
    if command -v javac >/dev/null 2>&1; then
        JDK_HOME="$(dirname "$(dirname "$(readlink -f "$(command -v javac)")")")"
    fi
fi

if [[ -z "${JDK_HOME}" || ! -x "${JDK_HOME}/bin/javac" ]]; then
    echo "Error: JDK 17+ not found. Set JAVA_HOME or pass --jdk-home /path/to/jdk-17." >&2
    exit 1
fi

if [[ -z "${ANDROID_SDK}" || ! -x "${ANDROID_SDK}/build-tools/35.0.0/aapt2" ]]; then
    echo "Error: Android SDK (build-tools 35.0.0 & platforms/android-35) not found. Set ANDROID_HOME or pass --android-sdk /path/to/android-sdk." >&2
    exit 1
fi

BUILD_DIR="${PROJ_DIR}/build"
BT_DIR="${ANDROID_SDK}/build-tools/35.0.0"
ANDROID_JAR="${ANDROID_SDK}/platforms/android-35/android.jar"

if [[ ! -f "${ANDROID_JAR}" ]]; then
    echo "Error: ${ANDROID_JAR} not found. Install Android SDK platform android-35." >&2
    exit 1
fi

export JAVA_HOME="${JDK_HOME}"
export PATH="${JDK_HOME}/bin:${PATH}"

rm -rf "${BUILD_DIR}"
mkdir -p "${BUILD_DIR}/res_flat" "${BUILD_DIR}/gen" "${BUILD_DIR}/classes" "${BUILD_DIR}/dex"

echo "[1/5] Compiling resources (aapt2)..."
"${BT_DIR}/aapt2" compile --dir "${PROJ_DIR}/res" -o "${BUILD_DIR}/res_flat/res.zip"
"${BT_DIR}/aapt2" link \
    -I "${ANDROID_JAR}" \
    --manifest "${PROJ_DIR}/AndroidManifest.xml" \
    --java "${BUILD_DIR}/gen" \
    -o "${BUILD_DIR}/unaligned.apk" \
    "${BUILD_DIR}/res_flat/res.zip"

echo "[2/5] Compiling Java sources (javac)..."
mapfile -t JAVA_FILES < <(find "${PROJ_DIR}/src" "${BUILD_DIR}/gen" -type f -name "*.java" | sort)
"${JDK_HOME}/bin/javac" -encoding UTF-8 --release 11 -classpath "${ANDROID_JAR}" -d "${BUILD_DIR}/classes" "${JAVA_FILES[@]}"

echo "[3/5] Converting bytecode to DEX (d8)..."
"${JDK_HOME}/bin/jar" cf "${BUILD_DIR}/classes.jar" -C "${BUILD_DIR}/classes" .
"${BT_DIR}/d8" --min-api 26 --lib "${ANDROID_JAR}" --output "${BUILD_DIR}/dex" "${BUILD_DIR}/classes.jar"

echo "[4/5] Packaging and aligning APK..."
(cd "${BUILD_DIR}/dex" && "${JDK_HOME}/bin/jar" uf "${BUILD_DIR}/unaligned.apk" classes.dex)
"${BT_DIR}/zipalign" -f -p 4 "${BUILD_DIR}/unaligned.apk" "${BUILD_DIR}/aligned.apk"

echo "[5/5] Signing APK (apksigner v2/v3)..."
if [[ ! -f "${KEYSTORE}" ]]; then
    "${JDK_HOME}/bin/keytool" -genkeypair -v \
        -keystore "${KEYSTORE}" -storepass "${KEY_PASS}" -keypass "${KEY_PASS}" \
        -alias "${KEY_ALIAS}" -keyalg RSA -keysize 2048 -validity 10000 \
        -dname "CN=DuckStepDuo, O=OpenSource, C=US"
fi

"${BT_DIR}/apksigner" sign \
    --ks "${KEYSTORE}" --ks-pass "pass:${KEY_PASS}" --key-pass "pass:${KEY_PASS}" --ks-key-alias "${KEY_ALIAS}" \
    --out "${OUT_APK}" "${BUILD_DIR}/aligned.apk"

"${BT_DIR}/apksigner" verify --verbose "${OUT_APK}"

echo "BUILD OK -> ${OUT_APK}"
