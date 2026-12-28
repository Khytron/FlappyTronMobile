package com.khytron.flappytron.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BirdSkinCatalogTest {

    @Test
    fun catalogDefinesAllNineSkinsAtExactRequestedMilestones() {
        val milestones = BirdSkinCatalog.allSkins.map { it.requiredPb }
        assertEquals(listOf(0, 20, 50, 100, 150, 200, 300, 500, 1000), milestones)
        assertEquals("classic", BirdSkinCatalog.allSkins.first().id)
        assertEquals("celestial_sovereign", BirdSkinCatalog.allSkins.last().id)
        assertTrue(BirdSkinCatalog.allSkins.last().hasPrismaticTrail)
        assertEquals(SkinRarity.ASCENDED, BirdSkinCatalog.allSkins.last().rarity)
    }

    @Test
    fun unlockChecksAndPendingEggsTrackMilestoneProgressProperly() {
        assertEquals(1, BirdSkinCatalog.unlockedSkinsForPb(0).size)
        assertEquals(1, BirdSkinCatalog.unlockedSkinsForPb(19).size)
        assertEquals(2, BirdSkinCatalog.unlockedSkinsForPb(20).size)
        assertEquals(4, BirdSkinCatalog.unlockedSkinsForPb(100).size)
        assertEquals(9, BirdSkinCatalog.unlockedSkinsForPb(1000).size)

        assertTrue(BirdSkinCatalog.isSkinUnlocked("bluejay", 20))
        assertFalse(BirdSkinCatalog.isSkinUnlocked("bluejay", 19))
        assertFalse(BirdSkinCatalog.isSkinUnlocked("unknown_id", 1000))

        // Pending eggs never include classic (pb 0) and skip hatched IDs
        val pendingAt100 = BirdSkinCatalog.pendingEggsToHatch(
            bestPb = 100,
            hatchedSkinIds = setOf("classic", "bluejay"),
        )
        assertEquals(listOf("emerald_falcon", "cyber_hawk"), pendingAt100.map { it.id })

        assertTrue(
            BirdSkinCatalog.pendingEggsToHatch(
                bestPb = 1000,
                hatchedSkinIds = BirdSkinCatalog.allSkins.map { it.id }.toSet(),
            ).isEmpty()
        )
    }

    @Test
    fun findByIdFallsBackToClassicForUnknownIds() {
        assertEquals("classic", BirdSkinCatalog.findById("nonexistent").id)
        assertEquals("magma_phoenix", BirdSkinCatalog.findById("magma_phoenix").id)
    }
}
