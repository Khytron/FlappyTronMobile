package com.khytron.flappytron.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LeaderboardValidationTest {

    @Test
    fun sanitizeStripsSymbolsAndSpacesAndCapsAtFifteenChars() {
        assertEquals("Khytron123", LeaderboardRepository.sanitizePlayerName("Khytron_123!@# "))
        assertEquals("ABCDEFGHIJKLMNO", LeaderboardRepository.sanitizePlayerName("ABCDEFGHIJKLMNOPQRST"))
        assertEquals("", LeaderboardRepository.sanitizePlayerName("!@#\$%^&*()"))
    }

    @Test
    fun validatesAlphanumericNamesBetweenOneAndFifteenChars() {
        assertTrue(LeaderboardRepository.isValidPlayerName("Khytron"))
        assertTrue(LeaderboardRepository.isValidPlayerName("Player01"))
        assertTrue(LeaderboardRepository.isValidPlayerName("A12345678901234"))
        assertFalse(LeaderboardRepository.isValidPlayerName(""))
        assertFalse(LeaderboardRepository.isValidPlayerName("A123456789012345")) // 16 chars
        assertFalse(LeaderboardRepository.isValidPlayerName("Bad Name"))
        assertFalse(LeaderboardRepository.isValidPlayerName("Bad_Name!"))
    }
}
