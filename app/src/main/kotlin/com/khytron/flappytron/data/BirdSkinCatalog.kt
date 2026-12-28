package com.khytron.flappytron.data

enum class SkinRarity(
    val label: String,
    val accentColor: Long,
    val glowColor: Long,
) {
    STARTER("STARTER", 0xFF8A94A6, 0xFFFFD447),
    UNCOMMON("UNCOMMON", 0xFF38BDF8, 0xFF7AE2FF),
    RARE("RARE", 0xFFEF4444, 0xFFFF6B78),
    EPIC("EPIC", 0xFF00F5FF, 0xFF38BDF8),
    MYTHIC("MYTHIC", 0xFFFF7A21, 0xFFFFD447),
    LEGENDARY("LEGENDARY", 0xFFA855F7, 0xFFE9D5FF),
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
)

object BirdSkinCatalog {
    const val DEFAULT_SKIN_ID = "classic"

    val allSkins: List<BirdSkinSpec> = listOf(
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
            id = "crimson_ninja",
            name = "SHADOW SHINOBI",
            requiredPb = 50,
            rarity = SkinRarity.RARE,
            eggShellPrimary = 0xFF545C7A,
            eggShellSecondary = 0xFF222638,
            eggSpotColor = 0xFFFF3B4E,
            featherPalette = intArrayOf(0xFF3B4E, 0xE6EEFF, 0x9B1D2C),
        ),
        BirdSkinSpec(
            id = "cyber_tron",
            name = "CYBER TRON",
            requiredPb = 100,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFF2B56A8,
            eggShellSecondary = 0xFF0F1B3D,
            eggSpotColor = 0xFF00F5FF,
            featherPalette = intArrayOf(0x00F5FF, 0xFF2E93, 0xD9FFFF),
        ),
        BirdSkinSpec(
            id = "golden_king",
            name = "ROYAL SOVEREIGN",
            requiredPb = 150,
            rarity = SkinRarity.EPIC,
            eggShellPrimary = 0xFFFFCF40,
            eggShellSecondary = 0xFFD97706,
            eggSpotColor = 0xFFE63946,
            featherPalette = intArrayOf(0xFFF4A8, 0xFFD447, 0xFFFFFF),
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
            id = "frost_valkyrie",
            name = "GLACIER VALKYRIE",
            requiredPb = 300,
            rarity = SkinRarity.MYTHIC,
            eggShellPrimary = 0xFF38BDF8,
            eggShellSecondary = 0xFF1E3A8A,
            eggSpotColor = 0xFFFFFFFF,
            featherPalette = intArrayOf(0xFFFFFF, 0x9EE8FF, 0x38BDF8),
        ),
        BirdSkinSpec(
            id = "void_reaper",
            name = "ASTRAL PHANTOM",
            requiredPb = 500,
            rarity = SkinRarity.LEGENDARY,
            eggShellPrimary = 0xFF6D28D9,
            eggShellSecondary = 0xFF2E1065,
            eggSpotColor = 0xFF5CE1FF,
            featherPalette = intArrayOf(0xE9D5FF, 0xA855F7, 0x5CE1FF),
        ),
        BirdSkinSpec(
            id = "prismatic_god",
            name = "SOLAR SERAPHIM",
            requiredPb = 1000,
            rarity = SkinRarity.ASCENDED,
            eggShellPrimary = 0xFFFFFDF5,
            eggShellSecondary = 0xFFFFE882,
            eggSpotColor = 0xFFFF75C3,
            featherPalette = intArrayOf(0xFFE882, 0x5CE1FF, 0xFF75C3, 0x52FFBE, 0xFFFFFF),
            hasPrismaticTrail = true,
        ),
    )

    fun findById(skinId: String): BirdSkinSpec {
        return allSkins.firstOrNull { it.id == skinId } ?: allSkins.first()
    }

    fun isSkinUnlocked(skinId: String, bestPb: Int): Boolean {
        val spec = allSkins.firstOrNull { it.id == skinId } ?: return false
        return bestPb >= spec.requiredPb
    }

    fun unlockedSkinsForPb(bestPb: Int): List<BirdSkinSpec> {
        return allSkins.filter { bestPb >= it.requiredPb }
    }

    /**
     * Returns milestone eggs unlocked by [bestPb] that have NOT yet been hatched,
     * ordered from lowest PB milestone to highest.
     */
    fun pendingEggsToHatch(bestPb: Int, hatchedSkinIds: Set<String>): List<BirdSkinSpec> {
        return allSkins.filter { spec ->
            spec.requiredPb > 0 && bestPb >= spec.requiredPb && spec.id !in hatchedSkinIds
        }
    }
}
