package com.khytron.flappytron.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LeaderboardRepositoryTest {

    @Test
    fun sanitizesAndValidatesAlphanumericNamesWithFifteenCharLimit() {
        assertEquals("Khytron123", LeaderboardRepository.sanitizePlayerName("Khytron_123!@#"))
        assertEquals("ABCDEFGHIJKLMNO", LeaderboardRepository.sanitizePlayerName("ABCDEFGHIJKLMNOPQRST"))
        assertTrue(LeaderboardRepository.isValidPlayerName("Player01"))
        assertFalse(LeaderboardRepository.isValidPlayerName(""))
        assertFalse(LeaderboardRepository.isValidPlayerName("Bad Name"))
        assertFalse(LeaderboardRepository.isValidPlayerName("ABCDEFGHIJKLMNOP"))
    }

    @Test
    fun parsesJsonStringOwnerValuesCorrectly() {
        assertEquals("6f620867d4b44fa89b02eef9a3a4ed30", LeaderboardRepository.parseJsonStringValue("\"6f620867d4b44fa89b02eef9a3a4ed30\""))
        assertNull(LeaderboardRepository.parseJsonStringValue("null"))
        assertNull(LeaderboardRepository.parseJsonStringValue("   "))
        assertNull(LeaderboardRepository.parseJsonStringValue("\"\""))
    }

    @Test
    fun detectsValidHttpsFirebaseUrlsOnly() {
        assertTrue(LeaderboardRepository.isFirebaseUrlConfigured("https://flappytron-50ea1-default-rtdb.asia-southeast1.firebasedatabase.app"))
        assertTrue(LeaderboardRepository.isFirebaseUrlConfigured("https://example-default-rtdb.firebaseio.com/"))
        assertFalse(LeaderboardRepository.isFirebaseUrlConfigured("http://example-default-rtdb.firebaseio.com"))
        assertFalse(LeaderboardRepository.isFirebaseUrlConfigured(""))
        assertFalse(LeaderboardRepository.isFirebaseUrlConfigured("https://example.com"))
    }
}
