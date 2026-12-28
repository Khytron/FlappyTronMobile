package com.khytron.flappytron.data

enum class SkinRarity(
    val label: String,
    val accentColor: Long,
    val glowColor: Long,
) {
    STARTER("STARTER", 0xFF8A94A6, 0xFFFFD447),
    UNCOMMON("UNCOMMON", 0xFF38BDF8, 0xFF7AE2FF),
    RARE("RARE", 0xFF22C55E, 0xFF7BF5AC),
    EPIC("EPIC", 0xFF00E5FF, 0xFF38BDF8),
    MYTHIC("MYTHIC", 0xFFFF7A21, 0xFFFFD447),
    LEGENDARY("LEGENDARY", 0xFFA855F7, 0xFFFFD447),
    ASCENDED("ASCENDED", 0xFFFFE882, 0xFF5CE1FF),
}

data class BirdSkinSpec(
    val id: String,
    val name: String,
    val requiredPb: Int,
    val rarity: SkinRarity,
    val eggShellPrimary: Long,
    val eggShellSecondary: Long,
    val eggSpotColor: Long,
    val featherPalette: IntArray,
    val hasPrismaticTrail: Boolean = false,
    val isHardMode: Boolean = false,
)

object BirdSkinCatalog {
    const val DEFAULT_SKIN_ID = "classic"

    val normalSkins: List<BirdSkinSpec> = listOf(
        BirdSkinSpec(
            id = "classic",
            name = "CLASSIC FLAPPY",
            requiredPb = 0,
            rarity = SkinRarity.STARTER,
            eggShellPrimary = 0xFFFFD447,
            eggShellSecondary = 0xFFF59E0B,
            eggSpotColor = 0xFFFFF4CE,
            featherPalette = intArrayOf(0xFFFFFF, 0xFFF4CE, 0xFFD966),
        ),
        BirdSkinSpec(
            id = "bluejay",
            name = "AZURE ROBIN",
            requiredPb = 20,
            rarity = SkinRarity.UNCOMMON,
            eggShellPrimary = 0xFF2E86FF,
            eggShellSecondary = 0xFF1D4ED8,
            eggSpotColor = 0xFFE8F4FF,
            featherPalette = intArrayOf(0xFFFFFF, 0x7AE2FF, 0x2E86FF),
        ),
        BirdSkinSpec(
            id = "emerald_falcon",
            name = "EMERALD FALCON",
            requiredPb = 50,
            rarity = SkinRarity.RARE,
            eggShellPrimary = 0xFF16B966,
            eggShellSecondary = 0xFF0D7A42,
            eggSpotColor = 0xFFFFF6DC,
            featherPalette = intArrayOf(0x7BF5AC, 0x16B966, 0xFFD447),
        ),
        BirdSkinSpec(
            id = "cyber_hawk",
            name = "NEON MECH",
            requiredPb = 100,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFF8EA8CC,
            eggShellSecondary = 0xFF3C5885,
            eggSpotColor = 0xFF18E2FF,
            featherPalette = intArrayOf(0x18E2FF, 0xE6F1FF, 0x3C5885),
        ),
        BirdSkinSpec(
            id = "royal_emperor",
            name = "CRIMSON EMPEROR",
            requiredPb = 150,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFFFFF5DF,
            eggShellSecondary = 0xFFE6CFA3,
            eggSpotColor = 0xFFD11D3B,
            featherPalette = intArrayOf(0xFFD447, 0xD11D3B, 0xFFF9EB),
        ),
        BirdSkinSpec(
            id = "magma_phoenix",
            name = "INFERNO PHOENIX",
            requiredPb = 200,
            rarity = SkinRarity.MYTHIC,
            eggShellPrimary = 0xFFC92A1E,
            eggShellSecondary = 0xFF5C1210,
            eggSpotColor = 0xFFFFD94A,
            featherPalette = intArrayOf(0xFFFBE0, 0xFF8C1A, 0xFF3B1F),
        ),
        BirdSkinSpec(
            id = "frost_guardian",
            name = "ARCTIC GRIFFIN",
            requiredPb = 300,
            rarity = SkinRarity.MYTHIC,
            eggShellPrimary = 0xFFD6F4FF,
            eggShellSecondary = 0xFF7AE6FF,
            eggSpotColor = 0xFF2563EB,
            featherPalette = intArrayOf(0xFFFFFF, 0x7AE6FF, 0x2563EB),
        ),
        BirdSkinSpec(
            id = "shadow_dragon",
            name = "OBSIDIAN DRAGON",
            requiredPb = 500,
            rarity = SkinRarity.LEGENDARY,
            eggShellPrimary = 0xFF6D28D9,
            eggShellSecondary = 0xFF3B1478,
            eggSpotColor = 0xFFFFD447,
            featherPalette = intArrayOf(0xFFD447, 0xC084FC, 0x6D28D9),
        ),
        BirdSkinSpec(
            id = "celestial_sovereign",
            name = "CELESTIAL SERAPH",
            requiredPb = 1000,
            rarity = SkinRarity.ASCENDED,
            eggShellPrimary = 0xFF312E81,
            eggShellSecondary = 0xFF1E1B4B,
            eggSpotColor = 0xFFFFE866,
            featherPalette = intArrayOf(0xFFE866, 0x5CE1FF, 0xFFFDF7, 0x2CE0FF, 0xF5B027),
            hasPrismaticTrail = true,
        ),
    )

    val hardSkins: List<BirdSkinSpec> = listOf(
        BirdSkinSpec(
            id = "hard_vanguard",
            name = "CRIMSON VANGUARD",
            requiredPb = 20,
            rarity = SkinRarity.UNCOMMON,
            eggShellPrimary = 0xFFD63638,
            eggShellSecondary = 0xFF7F1D1D,
            eggSpotColor = 0xFFFFD447,
            featherPalette = intArrayOf(0xFF7A66, 0xD63638, 0xFFD447),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_viper",
            name = "VENOM VIPER",
            requiredPb = 50,
            rarity = SkinRarity.RARE,
            eggShellPrimary = 0xFF146638,
            eggShellSecondary = 0xFF0A381F,
            eggSpotColor = 0xFFB4FF70,
            featherPalette = intArrayOf(0xB4FF70, 0x2CE05A, 0xFFD447),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_storm",
            name = "STORM VALKYRIE",
            requiredPb = 100,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFF1D4ED8,
            eggShellSecondary = 0xFF1E3A8A,
            eggSpotColor = 0xFFFFE866,
            featherPalette = intArrayOf(0xFFE866, 0x7DC8FF, 0x2D6DF6),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_shogun",
            name = "SAMURAI SHOGUN",
            requiredPb = 150,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFF7F1D2D,
            eggShellSecondary = 0xFF450A14,
            eggSpotColor = 0xFFFFD447,
            featherPalette = intArrayOf(0xFFD447, 0xF87171, 0xFFF4DE),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_solar",
            name = "SOLAR TITAN",
            requiredPb = 200,
            rarity = SkinRarity.MYTHIC,
            eggShellPrimary = 0xFFEA580C,
            eggShellSecondary = 0xFF9A3412,
            eggSpotColor = 0xFFFFFDF2,
            featherPalette = intArrayOf(0xFFFDF2, 0xFFE047, 0xFF6B14),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_frost_king",
            name = "FROST REAPER",
            requiredPb = 300,
            rarity = SkinRarity.MYTHIC,
            eggShellPrimary = 0xFF1E3A8A,
            eggShellSecondary = 0xFF0F172A,
            eggSpotColor = 0xFFFFFFFF,
            featherPalette = intArrayOf(0xFFFFFF, 0x67E8F9, 0x22D3EE),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_wyvern",
            name = "CRIMSON WYVERN",
            requiredPb = 500,
            rarity = SkinRarity.LEGENDARY,
            eggShellPrimary = 0xFF9F1239,
            eggShellSecondary = 0xFF4C0519,
            eggSpotColor = 0xFFFFE866,
            featherPalette = intArrayOf(0xFFE866, 0xFF8C1A, 0xFB7185),
            isHardMode = true,
        ),
        BirdSkinSpec(
            id = "hard_eclipse",
            name = "ECLIPSE EMPEROR",
            requiredPb = 1000,
            rarity = SkinRarity.ASCENDED,
            eggShellPrimary = 0xFF2E1065,
            eggShellSecondary = 0xFF14072B,
            eggSpotColor = 0xFFFF75C3,
            featherPalette = intArrayOf(0xFFD94A, 0xFF75C3, 0xC084FC, 0xFFFDF0, 0xFF3DA5),
            hasPrismaticTrail = true,
            isHardMode = true,
        ),
    )

    val allSkins: List<BirdSkinSpec> = normalSkins + hardSkins

    fun findById(skinId: String): BirdSkinSpec {
        return allSkins.firstOrNull { it.id == skinId } ?: normalSkins.first()
    }

    fun isSkinUnlocked(skinId: String, normalPb: Int, hardPb: Int = 0): Boolean {
        val spec = allSkins.firstOrNull { it.id == skinId } ?: return false
        val relevantPb = if (spec.isHardMode) hardPb else normalPb
        return relevantPb >= spec.requiredPb
    }

    fun unlockedSkinsForPbs(normalPb: Int, hardPb: Int = 0): List<BirdSkinSpec> {
        return allSkins.filter { spec ->
            val relevantPb = if (spec.isHardMode) hardPb else normalPb
            relevantPb >= spec.requiredPb
        }
    }

    /**
     * Returns milestone eggs unlocked by [normalPb] (Normal skins) or [hardPb] (Hard skins)
     * that have NOT yet been hatched, ordered Normal first then Hard, lowest milestone to highest.
     */
    fun pendingEggsToHatch(
        normalPb: Int,
        hardPb: Int,
        hatchedSkinIds: Set<String>,
    ): List<BirdSkinSpec> {
        return allSkins.filter { spec ->
            val relevantPb = if (spec.isHardMode) hardPb else normalPb
            spec.requiredPb > 0 && relevantPb >= spec.requiredPb && spec.id !in hatchedSkinIds
        }
    }
}
