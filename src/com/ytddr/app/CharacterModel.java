package com.ytddr.app;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * High-Fidelity 3D Dancer Model supporting Sculpted Female (Dua Lipa Concert Base),
 * Sculpted Male, and 7 matching sculpted Mascot/Animal bases with 11 customization slots.
 */
public final class CharacterModel {

    // 9 High-Fidelity Sculpted Bases
    public static final int BASE_FEMALE = 0; // Dua Lipa "Live From Mexico" inspired realistic female base!
    public static final int BASE_MALE   = 1; // Sculpted athletic male base
    public static final int BASE_FOX    = 2;
    public static final int BASE_CAT    = 3;
    public static final int BASE_BUNNY  = 4;
    public static final int BASE_BEAR   = 5;
    public static final int BASE_FROG   = 6;
    public static final int BASE_BOT    = 7;
    public static final int BASE_DUCK   = 8;

    public static final String[] BASE_NAMES = {
            "Female (Pop)", "Male", "Fox", "Cat", "Bunny", "Bear", "Frog", "Cyber Bot", "Duck"
    };

    public static final String[] SKIN_NAMES = {
            "Olive Glow", "Warm Peach", "Golden Bronze", "Deep Espresso", "Porcelain",
            "Fox Sunset", "Sakura Plush", "Emerald Frog", "Golden Duck",
            "Midnight Fur", "Sky Alloy", "Cream Velvet", "Sunlit Olive",
            "Cosmic Violet", "Nebula Teal", "Rose Gold Alloy", "Starlight Pearl",
            "Alien Green", "Frost Snow", "Corgi Ginger", "Gingerbread Cookie", "Termite Amber"
    };
    public static final int[] SKIN_COLORS = {
            0xFFE2AE88, 0xFFF2C4A0, 0xFFC88B5D, 0xFF74452C, 0xFFF9DFCE,
            0xFFE26D28, 0xFFF4A3C0, 0xFF56C972, 0xFFF4C531,
            0xFF2E354D, 0xFF63BCEF, 0xFFF0E5D2, 0xFFEBB68E,
            0xFFB784F8, 0xFF42E8D8, 0xFFF4B6A4, 0xFFF8F2FF,
            0xFF6B8063, 0xFFDCEBFF, 0xFFD9863B, 0xFF9E5D2D, 0xFFC67B34
    };

    public static final String[] HAIR_NAMES = {
            "Flipped Pop Bob", "Long Wavy Cascade", "Sleek High Pony", "Spiky Arcade",
            "Glam Side Waves", "Twin Space Buns", "Voluminous Curls", "Pompadour",
            "Cyber Mohawk", "Clean / Natural", "Long Straight + Bangs",
            "Cosmic Twin Tails", "Starlight Wave Bob", "Holo Braids",
            "Phoenix Flame Spikes", "Galaxy Space Puffs", "Cyber Neon Curtain",
            "Side-Part Combover", "Santa Curly Beard", "Wild Curly Mop", "Neo Micro-Bob",
            "Wild Wolf Mane", "Shaggy Dude Hair", "Curly Mullet", "Wizard Long Beard",
            "Bigfoot Shaggy Fur"
    };

    public static final String[] ACCENT_NAMES = {
            "Jet Espresso", "Midnight Raven", "Warm Chestnut", "Platinum Blonde",
            "Cherry Red", "Neon Cyan", "Hot Magenta", "Electric Gold",
            "Royal Violet", "Emerald Pop", "Sunset Copper", "Rose Pink", "Chestnut Brown",
            "Cosmic Cyan", "Ultraviolet Pulse", "Solar Gold", "Sakura Holo", "Neon Mint",
            "Sandy Blonde"
    };
    public static final int[] ACCENT_COLORS = {
            0xFF1A1418, 0xFF141826, 0xFF5A3320, 0xFFEFE6D4,
            0xFFC81E3A, 0xFF22D3EE, 0xFFF43F5E, 0xFFFACC15,
            0xFF8B5CF6, 0xFF10B981, 0xFFEA580C, 0xFFF472B6, 0xFF362016,
            0xFF00F0FF, 0xFFA855F7, 0xFFFFD84D, 0xFFFF88DC, 0xFF34F5B5,
            0xFFA9843F
    };

    public static final String[] HEADGEAR_NAMES = {
            "Headset Mic", "Crystal Jewelry", "None", "DJ Headphones",
            "Concert Shades", "Arcade Crown", "Bucket Hat", "Backwards Cap",
            "Velvet Ribbon", "Halo Ring",
            "Neon Cat Ears", "Cosmic Star Tiara", "Holo Visor",
            "Laser DJ Shades", "Sakura Hairpins", "Angel Halo + Wings",
            "Thick Retro Glasses", "Santa Hat", "Nerd Aviator Glasses", "Knight Visor Helm",
            "Ghost Retro Shades", "Navy Dixie Cup Hat", "Pointed Wizard Hat", "Shinobi Hood",
            "Gridiron Helmet", "Vert Skate Helmet", "Icy Top Hat", "Straw Farmer Hat", "EVA Space Helmet"
    };

    public static final String[] OUTFIT_NAMES = {
            "Sailor Romper", "Glitter Bodysuit", "Golden Goddess", "Cropped Corset",
            "Track Jacket", "Varsity Jacket", "Disco Halter", "Cyber Armor",
            "Arcade Hoodie", "Stage Blazer", "Crop Top & Flares",
            "Prism Mesh Top", "Cosmic Starlight Suit", "Neon Cyber Jacket",
            "Velvet Idol Kimono", "Royal Gala Gown", "Galaxy Crop Hoodie",
            "Western Plaid Flannel", "Santa Velvet Suit", "Karate Gi + Black Belt",
            "Shining Plate Armor", "Neon Grid Catsuit", "Bedsheet Ghost",
            "Ancient Bandages", "Ripped Lumberjack", "Mr. Olympia Swole", "Dude Bathrobe",
            "Navy Sailor Uniform", "Cut-Off Muscle Tee", "Arcane Wizard Robes",
            "Shaggy Bigfoot Fur", "Black Shinobi Gi", "Martian Alien Skin", "Gridiron #54 Jersey",
            "Heather Skate Tee", "Inflatable Hot Dog", "Stacked Snowman", "Corgi Overalls",
            "Gingerbread Cookie", "Termite Chitin", "Farmer Overalls", "Apollo Spacesuit"
    };

    public static final String[] OUTFIT_COLOR_NAMES = {
            "Obsidian Sparkle", "Champagne Gold", "Crimson Velvet", "Arcade Cyan",
            "Royal Violet", "Pearl Silver", "Cobalt", "Emerald",
            "Sakura Rose", "Sunset Coral", "Jet Leather", "Acid Lime",
            "Nebula Magenta", "Electric Cyan", "Solar Gold", "Hologram White"
    };
    public static final int[] OUTFIT_COLORS = {
            0xFF252432, 0xFFD9A63A, 0xFFB91C3B, 0xFF06B6D4,
            0xFF6D28D9, 0xFFD8DFE9, 0xFF1D4ED8, 0xFF059669,
            0xFFEC4899, 0xFFFF5A4E, 0xFF121218, 0xFF65A30D,
            0xFFFF2A85, 0xFF00E5FF, 0xFFFFC837, 0xFFF2F6FF
    };

    public static final String[] BOTTOMS_NAMES = {
            "Stage Fishnets", "Mini Skirt", "Tailored Shorts", "Cargo Pants",
            "Slim Denim", "Disco Flares",
            "Cosmic Thigh-Highs", "Starlight Pleated Skirt", "Holo Hotpants", "Cyber Neon Pants",
            "Santa Velvet Pants", "White Karate Gi Pants", "Plate Leg Greaves", "Neon Grid Leggings",
            "Wrapped Leggings", "Torn Wolf Jeans", "Posing Trunks", "Plaid Pajama Shorts",
            "Navy Dress Trousers", "Shaggy Fur Legs", "Shinobi Shin Wraps",
            "Alien Bare Legs", "Gridiron Pants", "Skate Shorts + Pads", "Jet Black Pants",
            "Snowball Base", "Corgi Denim Overalls", "Frosted Cookie Legs", "Termite Legs", "Green Overalls", "Spacesuit Pants"
    };

    public static final String[] SHOES_NAMES = {
            "Thigh-High Boots", "Heeled Stage Boots", "Chunky Hi-Tops",
            "Neon Runners", "Retro Skates", "Cyber Greaves",
            "Holo Platform Boots", "Cosmic Star Heels", "Neon Hover Kicks", "Galaxy Roller Skates",
            "Santa Leather Boots", "Barefoot Dojo", "Steel Sabatons", "Cyber Wedge Boots",
            "Bandage Wraps", "Dude Jelly Sandals", "Giant Bigfoot Feet", "Black Tabi Boots",
            "Gridiron Cleats", "Canvas Skate Kicks", "Snow Stumps", "Corgi Paws", "Cookie Feet", "Bug Feet", "Farm Boots", "Lunar Boots"
    };

    public static final String[] BACK_NAMES = {
            "Faux-Fur Wrap", "None", "Stage Mic Only", "Crystal Wings",
            "Twin Jet Pack", "Hero Cape", "Mini Backpack", "Retro Boombox",
            "Cosmic Ribbon Wings", "Neon Butterfly Wings", "Starlight Cape",
            "Holo Guitar", "Cyber Thrusters", "Orbiting Planet Rings", "Neon Light Disc",
            "Trailing Bandages", "Shinobi Katana", "EVA Life-Support"
    };

    public static final String[] FACE_NAMES = {
            "Pop Star Glam", "Radiant Smile", "Fierce Stage", "Playful Wink",
            "Starry Idol", "Cyber Visor", "Natural Beauty",
            "Cosmic Star Eyes", "Cheeky Tongue Wink", "Hyper Idol Sparkle", "Cool Neon Shades",
            "Magnified Frown", "Jolly Santa", "Karate Battle Cry", "Knight Visor Glow", "SciFi Fierce",
            "Sheet Ghost Shades", "Glowing Mummy Eyes", "Feral Werewolf", "Swole Champion Grin",
            "Dude Goatee", "Dan Smug Goatee", "Wise Wizard", "Sasquatch Brow", "Ninja Mask Eyes",
            "Alien Obsidian Eyes", "Gridiron Focus", "Skater Focus", "Hotdog Grin", "Mean Frosty", "Real Corgi",
            "Gingy Icing Smile", "Timothy Termite", "Happy Farmer", "Gold Space Visor"
    };

    public static final int SLOT_BASE         = 0;
    public static final int SLOT_SKIN         = 1;
    public static final int SLOT_HAIR         = 2;
    public static final int SLOT_HAIR_COLOR   = 3;
    public static final int SLOT_HEADGEAR     = 4;
    public static final int SLOT_OUTFIT       = 5;
    public static final int SLOT_OUTFIT_COLOR = 6;
    public static final int SLOT_BOTTOMS      = 7;
    public static final int SLOT_SHOES        = 8;
    public static final int SLOT_BACK          = 9;
    public static final int SLOT_FACE          = 10;
    public static final int SLOT_SOLO_SPECIAL  = 11;
    public static final int SLOT_CROWD_SPECIAL = 12;
    public static final int SLOT_BREAKDANCE    = 13;
    public static final int SLOT_COUNT         = 14;

    public static final String[] SLOT_LABELS = {
            "Species / Base", "Skin / Fur Tone", "Hair / Style", "Hair / Accent",
            "Jewelry / Head", "Stage Outfit", "Outfit Color", "Bottoms",
            "Boots / Kicks", "Wrap / Flair", "Expression",
            "Solo Special", "Crowd Special", "Breakdancing"
    };

    // Selectable Solo Special Moves (index 0 = Auto Character Default; 1..N map directly to DanceChoreography.SPECIAL_*)
    public static final int[] SOLO_SPECIAL_IDS = {
            -1,
            DanceChoreography.SPECIAL_STAR_LEAP,
            DanceChoreography.SPECIAL_COSMIC_TWIRL,
            DanceChoreography.SPECIAL_HIGH_KICK_WAVE,
            DanceChoreography.SPECIAL_VOGUE_POSE_DROP,
            DanceChoreography.SPECIAL_DOUBLE_PIROUETTE,
            DanceChoreography.SPECIAL_HEART_CROWN_SWEEP,
            DanceChoreography.SPECIAL_KITTEN_TWIRL,
            DanceChoreography.SPECIAL_SANTA_GIFTS,
            DanceChoreography.SPECIAL_KARATE_STRIKE,
            DanceChoreography.SPECIAL_KNIGHT_SWORD,
            DanceChoreography.SPECIAL_LIGHT_DISC,
            DanceChoreography.SPECIAL_GHOST_FLOAT,
            DanceChoreography.SPECIAL_MUMMY_STOMP,
            DanceChoreography.SPECIAL_WEREWOLF_HOWL,
            DanceChoreography.SPECIAL_SWOLE_FLEX,
            DanceChoreography.SPECIAL_DUDE_ABIDES,
            DanceChoreography.SPECIAL_DAN_FASTBALL,
            DanceChoreography.SPECIAL_WIZARD_LIGHTNING,
            DanceChoreography.SPECIAL_SASQUATCH_ROAR,
            DanceChoreography.SPECIAL_NINJA_SMOKE,
            DanceChoreography.SPECIAL_ALIEN_BEAM,
            DanceChoreography.SPECIAL_SKATER_900,
            DanceChoreography.SPECIAL_HOTDOG_SQUIRT,
            DanceChoreography.SPECIAL_CORGI_TURKEY,
            DanceChoreography.SPECIAL_CORGI_SPLOOT,
            DanceChoreography.SPECIAL_GINGY_MILK,
            DanceChoreography.SPECIAL_TIMOTHY_SQUISH,
            DanceChoreography.SPECIAL_FARMER_SPRINKLER,
            DanceChoreography.SPECIAL_ASTRO_SHUTTLE
    };
    public static final String[] SOLO_SPECIAL_NAMES = {
            "Auto (Default)",
            "Star Leap", "Cosmic Twirl", "High Kick Wave", "Vogue Drop",
            "Double Pirouette", "Heart Crown", "Kitten Twirl", "Santa Gifts",
            "Karate Strike", "Knight Sword", "Light Disc", "Ghost Float",
            "Mummy Stomp", "Werewolf Howl", "Swole Flex", "The Dude Abides",
            "100 MPH Fastball", "Wizard Lightning", "Sasquatch Roar", "Ninja Smoke",
            "Alien Beam-Up", "Skater 900", "Hotdog Squirt", "Turkey Leg",
            "Corgi Sploot", "Milk Dunk", "Giant Squish", "Sprinkler Garden", "Shuttle Launch"
    };

    // Selectable Crowd Interaction Specials (index 0 = Auto Character Default; 1..N map to DanceChoreography.SPECIAL_*)
    public static final int[] CROWD_SPECIAL_IDS = {
            -1,
            DanceChoreography.SPECIAL_CROWD_DANCEOFF,
            DanceChoreography.SPECIAL_CROWD_CHESTBUMP,
            DanceChoreography.SPECIAL_CROWD_SPINKICK,
            DanceChoreography.SPECIAL_CROWD_OLLIE,
            DanceChoreography.SPECIAL_CROWD_ZAP_FLOAT,
            DanceChoreography.SPECIAL_FOOTBALL_TACKLE,
            DanceChoreography.SPECIAL_SNOWMAN_CARROT,
            DanceChoreography.SPECIAL_CORGI_BELLYRUB,
            DanceChoreography.SPECIAL_GINGY_BITE,
            DanceChoreography.SPECIAL_TIMOTHY_SPRAY,
            DanceChoreography.SPECIAL_ASTRO_ZEROG
    };
    public static final String[] CROWD_SPECIAL_NAMES = {
            "Auto (Default)",
            "Crowd Dance-Off", "Crowd Chest Bump", "Crowd Spin-Kick", "Crowd Ollie",
            "Crowd Zap Float", "Football Tackle", "Snowman Carrot", "Belly Rub",
            "Cookie Bite", "Bug Spray", "Zero-G Float"
    };

    public String name = "Paris Pop";
    public int base = BASE_FEMALE;
    public int skinIdx = 0;
    public int hairIdx = 0;
    public int hairColorIdx = 0;
    public int headgearIdx = 0;
    public int outfitIdx = 0;
    public int outfitColorIdx = 0;
    public int bottomsIdx = 0;
    public int shoesIdx = 0;
    public int backIdx = 0;
    public int faceIdx = 0;
    public int soloSpecialIdx = 0;      // 0 = Auto, 1..SOLO_SPECIAL_IDS.length-1
    public int crowdSpecialIdx = 0;     // 0 = Auto, 1..CROWD_SPECIAL_IDS.length-1
    public boolean allowBreakdance = true;

    public int getChosenSoloSpecialId() {
        return (soloSpecialIdx > 0 && soloSpecialIdx < SOLO_SPECIAL_IDS.length) ? SOLO_SPECIAL_IDS[soloSpecialIdx] : -1;
    }

    public int getChosenCrowdSpecialId() {
        return (crowdSpecialIdx > 0 && crowdSpecialIdx < CROWD_SPECIAL_IDS.length) ? CROWD_SPECIAL_IDS[crowdSpecialIdx] : -1;
    }

    public boolean isHuman() {
        return base == BASE_FEMALE || base == BASE_MALE;
    }

    public boolean isFemaleProportions() {
        return base == BASE_FEMALE || base == BASE_CAT || base == BASE_BUNNY;
    }

    public int getSlotValue(int slot) {
        switch (slot) {
            case SLOT_BASE:         return base;
            case SLOT_SKIN:         return skinIdx;
            case SLOT_HAIR:         return hairIdx;
            case SLOT_HAIR_COLOR:   return hairColorIdx;
            case SLOT_HEADGEAR:     return headgearIdx;
            case SLOT_OUTFIT:       return outfitIdx;
            case SLOT_OUTFIT_COLOR: return outfitColorIdx;
            case SLOT_BOTTOMS:      return bottomsIdx;
            case SLOT_SHOES:        return shoesIdx;
            case SLOT_BACK:          return backIdx;
            case SLOT_FACE:          return faceIdx;
            case SLOT_SOLO_SPECIAL:  return soloSpecialIdx;
            case SLOT_CROWD_SPECIAL: return crowdSpecialIdx;
            case SLOT_BREAKDANCE:    return allowBreakdance ? 1 : 0;
            default: return 0;
        }
    }

    public int getSlotCount(int slot) {
        switch (slot) {
            case SLOT_BASE:          return BASE_NAMES.length;
            case SLOT_SKIN:          return SKIN_NAMES.length;
            case SLOT_HAIR:          return HAIR_NAMES.length;
            case SLOT_HAIR_COLOR:    return ACCENT_NAMES.length;
            case SLOT_HEADGEAR:      return HEADGEAR_NAMES.length;
            case SLOT_OUTFIT:        return OUTFIT_NAMES.length;
            case SLOT_OUTFIT_COLOR:  return OUTFIT_COLORS.length;
            case SLOT_BOTTOMS:       return BOTTOMS_NAMES.length;
            case SLOT_SHOES:         return SHOES_NAMES.length;
            case SLOT_BACK:          return BACK_NAMES.length;
            case SLOT_FACE:          return FACE_NAMES.length;
            case SLOT_SOLO_SPECIAL:  return SOLO_SPECIAL_NAMES.length;
            case SLOT_CROWD_SPECIAL: return CROWD_SPECIAL_NAMES.length;
            case SLOT_BREAKDANCE:    return 2;
            default: return 1;
        }
    }

    public String getSlotValueName(int slot) {
        int v = getSlotValue(slot);
        switch (slot) {
            case SLOT_BASE:          return BASE_NAMES[v % BASE_NAMES.length];
            case SLOT_SKIN:          return SKIN_NAMES[v % SKIN_NAMES.length];
            case SLOT_HAIR:          return HAIR_NAMES[v % HAIR_NAMES.length];
            case SLOT_HAIR_COLOR:    return ACCENT_NAMES[v % ACCENT_NAMES.length];
            case SLOT_HEADGEAR:      return HEADGEAR_NAMES[v % HEADGEAR_NAMES.length];
            case SLOT_OUTFIT:        return OUTFIT_NAMES[v % OUTFIT_NAMES.length];
            case SLOT_OUTFIT_COLOR:  return OUTFIT_COLOR_NAMES[v % OUTFIT_COLOR_NAMES.length];
            case SLOT_BOTTOMS:       return BOTTOMS_NAMES[v % BOTTOMS_NAMES.length];
            case SLOT_SHOES:         return SHOES_NAMES[v % SHOES_NAMES.length];
            case SLOT_BACK:          return BACK_NAMES[v % BACK_NAMES.length];
            case SLOT_FACE:          return FACE_NAMES[v % FACE_NAMES.length];
            case SLOT_SOLO_SPECIAL:  return SOLO_SPECIAL_NAMES[v % SOLO_SPECIAL_NAMES.length];
            case SLOT_CROWD_SPECIAL: return CROWD_SPECIAL_NAMES[v % CROWD_SPECIAL_NAMES.length];
            case SLOT_BREAKDANCE:    return allowBreakdance ? "Enabled" : "Disabled";
            default: return "";
        }
    }

    public void cycleSlot(int slot, int delta) {
        int n = getSlotCount(slot);
        int cur = getSlotValue(slot);
        int next = (cur + delta % n + n) % n;
        switch (slot) {
            case SLOT_BASE:
                base = next;
                if (base == BASE_FEMALE) { skinIdx = 0; hairIdx = 0; hairColorIdx = 0; }
                else if (base == BASE_MALE) { skinIdx = 1; hairIdx = 3; }
                else if (base == BASE_FOX) skinIdx = 5;
                else if (base == BASE_CAT) skinIdx = 9;
                else if (base == BASE_BUNNY) skinIdx = 11;
                else if (base == BASE_BEAR) skinIdx = 3;
                else if (base == BASE_FROG) skinIdx = 7;
                else if (base == BASE_BOT) skinIdx = 10;
                else if (base == BASE_DUCK) skinIdx = 8;
                break;
            case SLOT_SKIN:          skinIdx = next; break;
            case SLOT_HAIR:          hairIdx = next; break;
            case SLOT_HAIR_COLOR:    hairColorIdx = next; break;
            case SLOT_HEADGEAR:      headgearIdx = next; break;
            case SLOT_OUTFIT:        outfitIdx = next; break;
            case SLOT_OUTFIT_COLOR:  outfitColorIdx = next; break;
            case SLOT_BOTTOMS:       bottomsIdx = next; break;
            case SLOT_SHOES:         shoesIdx = next; break;
            case SLOT_BACK:          backIdx = next; break;
            case SLOT_FACE:          faceIdx = next; break;
            case SLOT_SOLO_SPECIAL:  soloSpecialIdx = next; break;
            case SLOT_CROWD_SPECIAL: crowdSpecialIdx = next; break;
            case SLOT_BREAKDANCE:    allowBreakdance = (next == 1); break;
        }
    }

    public int getSkinColor()   { return SKIN_COLORS[skinIdx % SKIN_COLORS.length]; }
    public int getAccentColor() { return ACCENT_COLORS[hairColorIdx % ACCENT_COLORS.length]; }
    public int getOutfitColor() { return OUTFIT_COLORS[outfitColorIdx % OUTFIT_COLORS.length]; }

    public static final String[] PRESET_NAMES = {
            "Paris Pop", "Navy Sailor", "Midnight Diva", "Golden Idol", "DJ Fox",
            "Pop Bunny", "Disco Duck", "Cyber Bot", "Street Pro", "Bubs", "Santa",
            "Karate Guy", "Knight", "Future SciFi Girl", "Sheet Ghost", "Mummy",
            "Werewolf", "Swole Guy", "Duder", "Dan", "Wizard", "Sasquatch", "Ninja",
            "Alien", "Football Player", "Skateboarder", "Hotdog Man", "Snowman", "Corgi", "Gingy", "Timothy", "Farmer", "Astronaut"
    };

    public static final int PRESET_FOX        = 4;
    public static final int PRESET_BUBS       = 9;
    public static final int PRESET_SANTA      = 10;
    public static final int PRESET_KARATE     = 11;
    public static final int PRESET_KNIGHT     = 12;
    public static final int PRESET_SCIFI_GIRL = 13;
    public static final int PRESET_GHOST      = 14;
    public static final int PRESET_MUMMY      = 15;
    public static final int PRESET_WEREWOLF   = 16;
    public static final int PRESET_SWOLE      = 17;
    public static final int PRESET_DUDE       = 18;
    public static final int PRESET_DAN        = 19;
    public static final int PRESET_WIZARD     = 20;
    public static final int PRESET_SASQUATCH  = 21;
    public static final int PRESET_NINJA      = 22;
    public static final int PRESET_ALIEN      = 23;
    public static final int PRESET_FOOTBALL   = 24;
    public static final int PRESET_SKATER     = 25;
    public static final int PRESET_HOTDOG     = 26;
    public static final int PRESET_SNOWMAN    = 27;
    public static final int PRESET_CORGI      = 28;
    public static final int PRESET_GINGY      = 29;
    public static final int PRESET_TIMOTHY    = 30;
    public static final int PRESET_FARMER     = 31;
    public static final int PRESET_ASTRONAUT  = 32;

    /**
     * Resolves this dancer's preset index (0..PRESET_NAMES.length-1) for character-specific
     * announcer commentary, supporting both exact preset names and renamed custom variants.
     */
    public int resolvePresetIndex() {
        if (name != null) {
            for (int i = 0; i < PRESET_NAMES.length; i++) {
                if (PRESET_NAMES[i].equalsIgnoreCase(name.trim())) return i;
            }
        }
        switch (outfitIdx) {
            case 17: return PRESET_BUBS;
            case 18: return PRESET_SANTA;
            case 19: return PRESET_KARATE;
            case 20: return PRESET_KNIGHT;
            case 21: return PRESET_SCIFI_GIRL;
            case 22: return PRESET_GHOST;
            case 23: return PRESET_MUMMY;
            case 24: return PRESET_WEREWOLF;
            case 25: return PRESET_SWOLE;
            case 26: return PRESET_DUDE;
            case 27: return 1; // Navy Sailor
            case 28: return PRESET_DAN;
            case 29: return PRESET_WIZARD;
            case 30: return PRESET_SASQUATCH;
            case 31: return PRESET_NINJA;
            case 32: return PRESET_ALIEN;
            case 33: return PRESET_FOOTBALL;
            case 34: return PRESET_SKATER;
            case 35: return PRESET_HOTDOG;
            case 36: return PRESET_SNOWMAN;
            case 37: return PRESET_CORGI;
            case 38: return PRESET_GINGY;
            case 39: return PRESET_TIMOTHY;
            case 40: return PRESET_FARMER;
            case 41: return PRESET_ASTRONAUT;
            default: break;
        }
        if (base == BASE_FOX)   return PRESET_FOX;
        if (base == BASE_BUNNY) return 5; // Pop Bunny
        if (base == BASE_DUCK)  return 6; // Disco Duck
        if (base == BASE_BOT)   return 7; // Cyber Bot
        if (outfitIdx == 0)     return 0; // Paris Pop
        if (outfitIdx == 1)     return 2; // Midnight Diva
        if (outfitIdx == 2)     return 3; // Golden Idol
        if (outfitIdx == 5)     return 8; // Street Pro
        return -1;
    }

    public static CharacterModel createPreset(int idx) {
        CharacterModel c = new CharacterModel();
        int i = idx % PRESET_NAMES.length;
        if (i == 0) {
            // Iconic French club pop-star look: sunlit olive skin, center-part chin-length flipped dark chestnut bob,
            // cute natural hazel eyes & rose smile, black velvet sweetheart sailor romper, bare upper thighs,
            // opaque black thigh-high socks & sleek cheek headset mic!
            c.name = "Paris Pop"; c.base = BASE_FEMALE; c.skinIdx = 12; c.hairIdx = 0; c.hairColorIdx = 12;
            c.headgearIdx = 0; c.outfitIdx = 0; c.outfitColorIdx = 10; c.bottomsIdx = 2; c.shoesIdx = 0; c.backIdx = 1; c.faceIdx = 6;
            return c;
        }
        switch (i - 1) {
            case 0: // Navy Sailor (Classic Male Navy Dress Whites, Blue Sailor Collar, Black Neckerchief & Dixie Cup Hat!)
                c.name = "Navy Sailor"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 17; c.hairColorIdx = 2;
                c.headgearIdx = 21; c.outfitIdx = 27; c.outfitColorIdx = 6; c.bottomsIdx = 18; c.shoesIdx = 0; c.backIdx = 1; c.faceIdx = 1;
                break;
            case 1: // Midnight Diva (Obsidian Sparkle Bodysuit + Crystal Jewelry + Long Dark Waves!)
                c.name = "Midnight Diva"; c.base = BASE_FEMALE; c.skinIdx = 0; c.hairIdx = 1; c.hairColorIdx = 0;
                c.headgearIdx = 1; c.outfitIdx = 1; c.outfitColorIdx = 0; c.bottomsIdx = 0; c.shoesIdx = 0; c.backIdx = 0; c.faceIdx = 0;
                break;
            case 2: // Golden Idol (Champagne Gold Tour Finale Look!)
                c.name = "Golden Idol"; c.base = BASE_FEMALE; c.skinIdx = 0; c.hairIdx = 4; c.hairColorIdx = 0;
                c.headgearIdx = 1; c.outfitIdx = 2; c.outfitColorIdx = 1; c.bottomsIdx = 0; c.shoesIdx = 1; c.backIdx = 2; c.faceIdx = 1;
                break;
            case 3: // Reworked Stylized DJ Fox (Sculpted Red Fox Snout, Cheek Ruffs, Huge Pointed Ears, Dark Fox Paws, Bushy White-Tip Tail & DJ Headphones!)
                c.name = "DJ Fox"; c.base = BASE_FOX; c.skinIdx = 5; c.hairIdx = 9; c.hairColorIdx = 7;
                c.headgearIdx = 3; c.outfitIdx = 4; c.outfitColorIdx = 2; c.bottomsIdx = 2; c.shoesIdx = 11; c.backIdx = 7; c.faceIdx = 2;
                break;
            case 4: // Reworked Stylized Pop Bunny (Plush Rabbit Muzzle + Buck Teeth, Tall Two-Tone Ears, Fluffy Paws, Big Thumper Feet & Cotton Tail!)
                c.name = "Pop Bunny"; c.base = BASE_BUNNY; c.skinIdx = 6; c.hairIdx = 9; c.hairColorIdx = 3;
                c.headgearIdx = 8; c.outfitIdx = 3; c.outfitColorIdx = 8; c.bottomsIdx = 2; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 4;
                break;
            case 5: // Reworked Stylized Disco Duck (Plump Feathered Duck Body, Sculpted 2-Part Orange Bill, Real Feathered Wings, Webbed Duck Feet & Upturned Tail!)
                c.name = "Disco Duck"; c.base = BASE_DUCK; c.skinIdx = 8; c.hairIdx = 9; c.hairColorIdx = 10;
                c.headgearIdx = 2; c.outfitIdx = 6; c.outfitColorIdx = 4; c.bottomsIdx = 2; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 1;
                break;
            case 6: // Sculpted Textured Cyber Bot (Chunky Retro CRT TV Monitor Head + Twin Antennas + Animated Expressions!)
                c.name = "Cyber Bot"; c.base = BASE_BOT; c.skinIdx = 10; c.hairIdx = 9; c.hairColorIdx = 5;
                c.headgearIdx = 2; c.outfitIdx = 7; c.outfitColorIdx = 6; c.bottomsIdx = 3; c.shoesIdx = 5; c.backIdx = 4; c.faceIdx = 5;
                break;
            case 7: // Sculpted Textured Male Street Pro
                c.name = "Street Pro"; c.base = BASE_MALE; c.skinIdx = 2; c.hairIdx = 3; c.hairColorIdx = 1;
                c.headgearIdx = 3; c.outfitIdx = 5; c.outfitColorIdx = 3; c.bottomsIdx = 3; c.shoesIdx = 2; c.backIdx = 1; c.faceIdx = 2;
                break;
            case 8: // Bubs (Thick Amber Glasses, Magnified Frown, Sandy Side-Part, Rust Western Plaid Flannel & Blue Jeans!)
                c.name = "Bubs"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 17; c.hairColorIdx = 18;
                c.headgearIdx = 16; c.outfitIdx = 17; c.outfitColorIdx = 2; c.bottomsIdx = 4; c.shoesIdx = 2; c.backIdx = 1; c.faceIdx = 11;
                break;
            case 9: // Santa Claus (Crimson Velvet Coat, Fluffy White Beard & Hat, Wide Leather Belt, Brown Cuffed Boots!)
                c.name = "Santa"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 18; c.hairColorIdx = 3;
                c.headgearIdx = 17; c.outfitIdx = 18; c.outfitColorIdx = 2; c.bottomsIdx = 10; c.shoesIdx = 10; c.backIdx = 1; c.faceIdx = 12;
                break;
            case 10: // Karate Guy (Wild Curly Mop, Big Aviator Nerd Glasses, Battle-Cry Stubble, White Gi + Black Belt, Barefoot!)
                c.name = "Karate Guy"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 19; c.hairColorIdx = 2;
                c.headgearIdx = 18; c.outfitIdx = 19; c.outfitColorIdx = 5; c.bottomsIdx = 11; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 13;
                break;
            case 11: // Medieval Knight (Plumed Visor Helm, Shining Plate Armor, Hero Cape, Steel Greaves & Broadsword Special!)
                c.name = "Knight"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 4;
                c.headgearIdx = 19; c.outfitIdx = 20; c.outfitColorIdx = 6; c.bottomsIdx = 12; c.shoesIdx = 12; c.backIdx = 5; c.faceIdx = 14;
                break;
            case 12: // Future SciFi Girl (Jet-Black Neo Micro-Bob, Glossy Neon Grid Catsuit, Cold-Shoulder Cyber Sleeves, Wedge Boots & Light Disc!)
                c.name = "Future SciFi Girl"; c.base = BASE_FEMALE; c.skinIdx = 4; c.hairIdx = 20; c.hairColorIdx = 0;
                c.headgearIdx = 2; c.outfitIdx = 21; c.outfitColorIdx = 3; c.bottomsIdx = 13; c.shoesIdx = 13; c.backIdx = 14; c.faceIdx = 15;
                break;
            case 13: // Sheet Ghost (Draped White Bedsheet Ghost Costume, Cool Black Retro Shades, Bare Hands & Dark Jeans underneath!)
                c.name = "Sheet Ghost"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 3;
                c.headgearIdx = 20; c.outfitIdx = 22; c.outfitColorIdx = 5; c.bottomsIdx = 4; c.shoesIdx = 2; c.backIdx = 1; c.faceIdx = 16;
                break;
            case 14: // Mummy (Ancient Linen Tomb Bandages, Glowing Golden-Emerald Eyes & Trailing Loose Wraps!)
                c.name = "Mummy"; c.base = BASE_MALE; c.skinIdx = 11; c.hairIdx = 9; c.hairColorIdx = 3;
                c.headgearIdx = 2; c.outfitIdx = 23; c.outfitColorIdx = 5; c.bottomsIdx = 14; c.shoesIdx = 14; c.backIdx = 15; c.faceIdx = 17;
                break;
            case 15: // Werewolf (Feral Snout, Pointed Wolf Ears, Shaggy Mane, Glowing Amber Eyes, Ripped Lumberjack Shirt & Torn Jeans!)
                c.name = "Werewolf"; c.base = BASE_FOX; c.skinIdx = 9; c.hairIdx = 21; c.hairColorIdx = 1;
                c.headgearIdx = 2; c.outfitIdx = 24; c.outfitColorIdx = 2; c.bottomsIdx = 15; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 18;
                break;
            case 16: // Swole Guy (Peak Championship Bodybuilder Proportions, Bald Shiny Head, Oiled Bronze Muscles & Posing Trunks #03!)
                c.name = "Swole Guy"; c.base = BASE_MALE; c.skinIdx = 3; c.hairIdx = 9; c.hairColorIdx = 0;
                c.headgearIdx = 2; c.outfitIdx = 25; c.outfitColorIdx = 4; c.bottomsIdx = 16; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 19;
                break;
            case 17: // Duder (Plush Open Taupe Bathrobe + Shawl Collar, White V-Neck Tee, Dark Shades, Wavy Surfer Hair, Full Goatee, Plaid Shorts & Brown Sandals!)
                c.name = "Duder"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 22; c.hairColorIdx = 2;
                c.headgearIdx = 20; c.outfitIdx = 26; c.outfitColorIdx = 1; c.bottomsIdx = 17; c.shoesIdx = 15; c.backIdx = 1; c.faceIdx = 20;
                break;
            case 18: // Dan (Curly Chestnut Mullet, Smug Squinted Goatee, Sleeveless Brown Cut-Off Muscle Tee, Jeans & 100 MPH Fastball Special!)
                c.name = "Dan"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 23; c.hairColorIdx = 2;
                c.headgearIdx = 2; c.outfitIdx = 28; c.outfitColorIdx = 10; c.bottomsIdx = 4; c.shoesIdx = 2; c.backIdx = 1; c.faceIdx = 21;
                break;
            case 19: // Wizard (Pointed Wide-Brim Wizard Hat, Long Silver-White Beard & Hair, Stone-Grey Arcane Robes, Crossed Leather Belts & Lightning Special!)
                c.name = "Wizard"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 24; c.hairColorIdx = 3;
                c.headgearIdx = 22; c.outfitIdx = 29; c.outfitColorIdx = 5; c.bottomsIdx = 3; c.shoesIdx = 10; c.backIdx = 1; c.faceIdx = 22;
                break;
            case 20: // Sasquatch (Massive Shaggy Bigfoot Fur, Heavy Ape Brow, Giant Feet & Gorilla Ground-Pound Roar Special!)
                c.name = "Sasquatch"; c.base = BASE_MALE; c.skinIdx = 3; c.hairIdx = 25; c.hairColorIdx = 12;
                c.headgearIdx = 2; c.outfitIdx = 30; c.outfitColorIdx = 10; c.bottomsIdx = 19; c.shoesIdx = 16; c.backIdx = 1; c.faceIdx = 23;
                break;
            case 21: // Ninja (Black Shinobi Hood & Mask, Fierce Narrowed Eyes, Black Gi + Sash, Tabi Boots, Katana & Smoke-Bomb Vanish!)
                c.name = "Ninja"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 0;
                c.headgearIdx = 23; c.outfitIdx = 31; c.outfitColorIdx = 10; c.bottomsIdx = 20; c.shoesIdx = 17; c.backIdx = 16; c.faceIdx = 24;
                break;
            case 22: // Alien (Bulbous Grey-Green Cranium, Huge Glossy Almond Black Eyes, Slender Wiry Extraterrestrial Frame & UFO Beam-Up!)
                c.name = "Alien"; c.base = BASE_MALE; c.skinIdx = 17; c.hairIdx = 9; c.hairColorIdx = 5;
                c.headgearIdx = 2; c.outfitIdx = 32; c.outfitColorIdx = 7; c.bottomsIdx = 21; c.shoesIdx = 11; c.backIdx = 1; c.faceIdx = 25;
                break;
            case 23: // Football Player (Gunmetal Helmet + 3D Facemask, Massive Shoulder Pads, Red #54 Jersey [No Logos!], Pewter Pants, Cleats & Crowd Tackle!)
                c.name = "Football Player"; c.base = BASE_MALE; c.skinIdx = 3; c.hairIdx = 9; c.hairColorIdx = 0;
                c.headgearIdx = 24; c.outfitIdx = 33; c.outfitColorIdx = 2; c.bottomsIdx = 22; c.shoesIdx = 18; c.backIdx = 1; c.faceIdx = 26;
                break;
            case 24: // Skateboarder (Matte-Black Vert Helmet, Heather Grey Skate Tee, Elbow & Knee Pads, Black Skate Shorts, Striped Crew Socks & Vans Kicks!)
                c.name = "Skateboarder"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 2;
                c.headgearIdx = 25; c.outfitIdx = 34; c.outfitColorIdx = 5; c.bottomsIdx = 23; c.shoesIdx = 19; c.backIdx = 1; c.faceIdx = 27;
                break;
            case 25: // Hotdog Man (Giant Inflatable Red Hot Dog, Wavy Mustard Zig-Zag, Toasted Bun Halves, Relish Seam, Dark Shades, Black Sleeves & Pants!)
                c.name = "Hotdog Man"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 2;
                c.headgearIdx = 20; c.outfitIdx = 35; c.outfitColorIdx = 2; c.bottomsIdx = 24; c.shoesIdx = 19; c.backIdx = 1; c.faceIdx = 28;
                break;
            case 26: // Snowman (Traditional 3-Snowball Stacked Body, Mean Scowling Coal Eyes & Frown, Carrot Nose, Icy Blue Top Hat & Gnarled Twig Arms!)
                c.name = "Snowman"; c.base = BASE_MALE; c.skinIdx = 18; c.hairIdx = 9; c.hairColorIdx = 5;
                c.headgearIdx = 26; c.outfitIdx = 36; c.outfitColorIdx = 6; c.bottomsIdx = 25; c.shoesIdx = 20; c.backIdx = 1; c.faceIdx = 29;
                break;
            case 27: // Corgi (Adorable Real Pembroke Welsh Corgi in Cute Indigo Denim Overalls & Mustard Shirt, Shorter Upright Dog Proportions & Fluffy Paws!)
                c.name = "Corgi"; c.base = BASE_FOX; c.skinIdx = 19; c.hairIdx = 9; c.hairColorIdx = 10;
                c.headgearIdx = 2; c.outfitIdx = 37; c.outfitColorIdx = 6; c.bottomsIdx = 26; c.shoesIdx = 21; c.backIdx = 1; c.faceIdx = 30;
                break;
            case 28: // Gingy (Baked Gingerbread Man Cookie with White Icing Eyes/Brows, Bright Red Icing Smile, Pink & Green Gumdrop Buttons & Wavy Frosting!)
                c.name = "Gingy"; c.base = BASE_MALE; c.skinIdx = 20; c.hairIdx = 9; c.hairColorIdx = 2;
                c.headgearIdx = 2; c.outfitIdx = 38; c.outfitColorIdx = 2; c.bottomsIdx = 27; c.shoesIdx = 22; c.backIdx = 1; c.faceIdx = 31;
                break;
            case 29: // Timothy (Stylized Cartoon Termite with Glossy Amber Chitin, Curved Mandibles, Bouncy Antennae, Striped Abdomen & 6 Bug Limbs!)
                c.name = "Timothy"; c.base = BASE_MALE; c.skinIdx = 21; c.hairIdx = 9; c.hairColorIdx = 2;
                c.headgearIdx = 2; c.outfitIdx = 39; c.outfitColorIdx = 1; c.bottomsIdx = 28; c.shoesIdx = 23; c.backIdx = 1; c.faceIdx = 32;
                break;
            case 30: // Farmer (Woven Straw Hat with Green Band, Golden Plaid Flannel, Forest-Green Overalls, Brown Farm Boots & Water-Shooting Sprinkler!)
                c.name = "Farmer"; c.base = BASE_MALE; c.skinIdx = 1; c.hairIdx = 9; c.hairColorIdx = 2;
                c.headgearIdx = 27; c.outfitIdx = 40; c.outfitColorIdx = 7; c.bottomsIdx = 29; c.shoesIdx = 24; c.backIdx = 1; c.faceIdx = 33;
                break;
            default: // Astronaut (Pressurized White Apollo EVA Spacesuit [No Logos!], Reflective Gold Bubble Visor, Chest RCU & Color Ports, PLSS Life-Support Pack & Moonwalk!)
                c.name = "Astronaut"; c.base = BASE_MALE; c.skinIdx = 18; c.hairIdx = 9; c.hairColorIdx = 5;
                c.headgearIdx = 28; c.outfitIdx = 41; c.outfitColorIdx = 5; c.bottomsIdx = 30; c.shoesIdx = 25; c.backIdx = 17; c.faceIdx = 34;
                break;
        }
        return c;
    }

    public void randomize() {
        java.util.Random r = new java.util.Random();
        // Keep randomized dancers cohesive: never mix human parts with non-human species parts!
        if (r.nextFloat() < 0.55f) {
            int[] humanSkins = {0, 1, 2, 3, 4, 12};
            base = r.nextBoolean() ? BASE_FEMALE : BASE_MALE;
            skinIdx = humanSkins[r.nextInt(humanSkins.length)];
            hairIdx = r.nextInt(17);
            hairColorIdx = r.nextInt(ACCENT_NAMES.length);
            headgearIdx = r.nextInt(16);
            outfitIdx = r.nextInt(17);
            outfitColorIdx = r.nextInt(OUTFIT_COLORS.length);
            bottomsIdx = r.nextInt(10);
            shoesIdx = r.nextInt(10);
            backIdx = r.nextInt(14);
            faceIdx = r.nextInt(11);
            name = BASE_NAMES[base].split(" ")[0] + " #" + (10 + r.nextInt(90));
        } else {
            int[] nonHumanPresets = {4, 5, 6, 7, 16, 21, 23, 27, 28, 29, 30};
            CharacterModel pick = createPreset(nonHumanPresets[r.nextInt(nonHumanPresets.length)]);
            this.base = pick.base;
            this.skinIdx = pick.skinIdx;
            this.hairIdx = pick.hairIdx;
            this.hairColorIdx = r.nextInt(ACCENT_NAMES.length);
            this.headgearIdx = pick.headgearIdx;
            this.outfitIdx = pick.outfitIdx;
            this.outfitColorIdx = r.nextInt(OUTFIT_COLORS.length);
            this.bottomsIdx = pick.bottomsIdx;
            this.shoesIdx = pick.shoesIdx;
            this.backIdx = pick.backIdx;
            this.faceIdx = pick.faceIdx;
            this.name = pick.name + " #" + (10 + r.nextInt(90));
        }
    }

    // Bump prefs version to v6 so P1 updates to arcade name "Paris Pop"!
    private static final String PREFS = "ytddr_characters_v6";
    public static final int CUSTOM_SLOT_COUNT = 8;

    public CharacterModel copy() {
        CharacterModel c = new CharacterModel();
        c.name = this.name;
        c.base = this.base;
        c.skinIdx = this.skinIdx;
        c.hairIdx = this.hairIdx;
        c.hairColorIdx = this.hairColorIdx;
        c.headgearIdx = this.headgearIdx;
        c.outfitIdx = this.outfitIdx;
        c.outfitColorIdx = this.outfitColorIdx;
        c.bottomsIdx = this.bottomsIdx;
        c.shoesIdx = this.shoesIdx;
        c.backIdx = this.backIdx;
        c.faceIdx = this.faceIdx;
        c.soloSpecialIdx = this.soloSpecialIdx;
        c.crowdSpecialIdx = this.crowdSpecialIdx;
        c.allowBreakdance = this.allowBreakdance;
        return c;
    }

    private static void saveWithPrefix(SharedPreferences sp, String p, CharacterModel m) {
        sp.edit()
                .putString(p + "name", m.name)
                .putInt(p + "base", m.base)
                .putInt(p + "skin", m.skinIdx)
                .putInt(p + "hair", m.hairIdx)
                .putInt(p + "hcol", m.hairColorIdx)
                .putInt(p + "head", m.headgearIdx)
                .putInt(p + "outf", m.outfitIdx)
                .putInt(p + "ocol", m.outfitColorIdx)
                .putInt(p + "botm", m.bottomsIdx)
                .putInt(p + "shoe", m.shoesIdx)
                .putInt(p + "back", m.backIdx)
                .putInt(p + "face", m.faceIdx)
                .putInt(p + "solosp", m.soloSpecialIdx)
                .putInt(p + "crwdsp", m.crowdSpecialIdx)
                .putBoolean(p + "brkdn", m.allowBreakdance)
                .putBoolean(p + "saved", true)
                .apply();
    }

    private static CharacterModel loadWithPrefix(SharedPreferences sp, String p, String fallbackName) {
        if (!sp.getBoolean(p + "saved", false)) return null;
        CharacterModel m = new CharacterModel();
        m.name = sp.getString(p + "name", fallbackName);
        m.base = sp.getInt(p + "base", 0);
        m.skinIdx = sp.getInt(p + "skin", 0);
        m.hairIdx = sp.getInt(p + "hair", 0);
        m.hairColorIdx = sp.getInt(p + "hcol", 0);
        m.headgearIdx = sp.getInt(p + "head", 0);
        m.outfitIdx = sp.getInt(p + "outf", 0);
        m.outfitColorIdx = sp.getInt(p + "ocol", 0);
        m.bottomsIdx = sp.getInt(p + "botm", 0);
        m.shoesIdx = sp.getInt(p + "shoe", 0);
        m.backIdx = sp.getInt(p + "back", 0);
        m.faceIdx = sp.getInt(p + "face", 0);
        m.soloSpecialIdx = Math.max(0, Math.min(SOLO_SPECIAL_IDS.length - 1, sp.getInt(p + "solosp", 0)));
        m.crowdSpecialIdx = Math.max(0, Math.min(CROWD_SPECIAL_IDS.length - 1, sp.getInt(p + "crwdsp", 0)));
        m.allowBreakdance = sp.getBoolean(p + "brkdn", true);
        return m;
    }

    public static void save(Context ctx, int playerIdx, CharacterModel m) {
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        saveWithPrefix(sp, "p" + playerIdx + "_", m);
    }

    public static CharacterModel load(Context ctx, int playerIdx) {
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        CharacterModel m = loadWithPrefix(sp, "p" + playerIdx + "_", playerIdx == 0 ? "Paris Pop" : "DJ Fox");
        if (m == null) return createPreset(playerIdx == 0 ? 0 : PRESET_FOX);
        return m;
    }

    public static void saveCustomSlot(Context ctx, int slotIdx, CharacterModel m) {
        if (slotIdx < 0 || slotIdx >= CUSTOM_SLOT_COUNT || m == null) return;
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        saveWithPrefix(sp, "slot" + slotIdx + "_", m);
    }

    public static CharacterModel loadCustomSlot(Context ctx, int slotIdx) {
        if (slotIdx < 0 || slotIdx >= CUSTOM_SLOT_COUNT) return null;
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return loadWithPrefix(sp, "slot" + slotIdx + "_", "Custom " + (slotIdx + 1));
    }

    public static void clearCustomSlot(Context ctx, int slotIdx) {
        if (slotIdx < 0 || slotIdx >= CUSTOM_SLOT_COUNT) return;
        SharedPreferences sp = ctx.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putBoolean("slot" + slotIdx + "_saved", false).apply();
    }
}
