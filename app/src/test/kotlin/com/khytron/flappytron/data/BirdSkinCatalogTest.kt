package com.khytron.flappytron.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BirdSkinCatalogTest {

    @Test
    fun catalogDefinesAllNormalAndHardSkinsAtExactMilestones() {
        assertEquals(17, BirdSkinCatalog.allSkins.size)
        assertEquals(
            listOf(0, 20, 50, 100, 150, 200, 300, 500, 1000),
            BirdSkinCatalog.normalSkins.map { it.requiredPb },
        )
        assertEquals(
            listOf(20, 50, 100, 150, 200, 300, 500, 1000),
            BirdSkinCatalog.hardSkins.map { it.requiredPb },
        )

        assertEquals("classic", BirdSkinCatalog.normalSkins.first().id)
        assertEquals("celestial_sovereign", BirdSkinCatalog.normalSkins.last().id)
        assertTrue(BirdSkinCatalog.normalSkins.last().hasPrismaticTrail)
        assertEquals(SkinRarity.ASCENDED, BirdSkinCatalog.normalSkins.last().rarity)

        assertEquals("hard_eclipse", BirdSkinCatalog.hardSkins.last().id)
        assertTrue(BirdSkinCatalog.hardSkins.last().hasPrismaticTrail)
        assertEquals(SkinRarity.ASCENDED, BirdSkinCatalog.hardSkins.last().rarity)
        assertTrue(BirdSkinCatalog.hardSkins.all { it.isHardMode })
        assertTrue(BirdSkinCatalog.normalSkins.none { it.isHardMode })
    }

    @Test
    fun normalAndHardUnlocksAreTrackedIndependently() {
        assertEquals(1, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 0, hardPb = 0).size)
        assertEquals(1, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 19, hardPb = 0).size)
        assertEquals(2, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 20, hardPb = 0).size)
        assertEquals(4, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 100, hardPb = 0).size)
        assertEquals(5, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 100, hardPb = 20).size)
        assertEquals(17, BirdSkinCatalog.unlockedSkinsForPbs(normalPb = 1000, hardPb = 1000).size)

        assertTrue(BirdSkinCatalog.isSkinUnlocked("bluejay", normalPb = 20, hardPb = 0))
        assertFalse(BirdSkinCatalog.isSkinUnlocked("bluejay", normalPb = 19, hardPb = 1000))
        assertFalse(BirdSkinCatalog.isSkinUnlocked("hard_vanguard", normalPb = 1000, hardPb = 19))
        assertTrue(BirdSkinCatalog.isSkinUnlocked("hard_vanguard", normalPb = 0, hardPb = 20))
        assertFalse(BirdSkinCatalog.isSkinUnlocked("unknown_id", normalPb = 1000, hardPb = 1000))

        // Pending eggs never include classic (pb 0) and track normal vs hard independently
        val pending = BirdSkinCatalog.pendingEggsToHatch(
            normalPb = 100,
            hardPb = 50,
            hatchedSkinIds = setOf("classic", "bluejay", "hard_vanguard"),
        )
        assertEquals(
            listOf("emerald_falcon", "cyber_hawk", "hard_viper"),
            pending.map { it.id },
        )

        assertTrue(
            BirdSkinCatalog.pendingEggsToHatch(
                normalPb = 1000,
                hardPb = 1000,
                hatchedSkinIds = BirdSkinCatalog.allSkins.map { it.id }.toSet(),
            ).isEmpty(),
        )
    }

    @Test
    fun findByIdFallsBackToClassicForUnknownIds() {
        assertEquals("classic", BirdSkinCatalog.findById("nonexistent").id)
        assertEquals("magma_phoenix", BirdSkinCatalog.findById("magma_phoenix").id)
        assertEquals("hard_eclipse", BirdSkinCatalog.findById("hard_eclipse").id)
    }
}
