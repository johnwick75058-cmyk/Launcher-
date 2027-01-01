package com.kumkum.home

import com.kumkum.home.vansh.VanshMessageProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VanshMessageProcessorTest {

    @Test
    fun rejectsMessagesWhenSenderMissingUnconfiguredOrMismatched() {
        val payload = mapOf("text" to "Hey!", "sender_uid" to "other_user")
        assertNull(VanshMessageProcessor.parseAndValidate(payload, allowedSenderAccount = "", nowMillis = 1000L))
        assertNull(VanshMessageProcessor.parseAndValidate(payload, allowedSenderAccount = "vansh_uid_123", nowMillis = 1000L))
        assertNull(
            VanshMessageProcessor.parseAndValidate(
                mapOf("text" to "Hey!"),
                allowedSenderAccount = "vansh_uid_123",
                nowMillis = 1000L
            )
        )
        assertNull(
            VanshMessageProcessor.parseAndValidate(
                mapOf("text" to "   ", "sender_uid" to "vansh_uid_123"),
                allowedSenderAccount = "vansh_uid_123",
                nowMillis = 1000L
            )
        )
    }

    @Test
    fun acceptsVerifiedSenderClampsMinutesAndComputesExpiry() {
        val now = 1_000_000L
        val defaultMsg = VanshMessageProcessor.parseAndValidate(
            data = mapOf("text" to "Drink water!", "sender_uid" to "vansh_uid_123"),
            allowedSenderAccount = "vansh_uid_123",
            nowMillis = now
        )
        assertNotNull(defaultMsg)
        assertEquals("Drink water!", defaultMsg!!.text)
        assertEquals(now + 10 * 60_000L, defaultMsg.expiresAtMillis)

        // Clamped within 5..10 minutes
        assertEquals(5, VanshMessageProcessor.parseDurationMinutes("2"))
        assertEquals(7, VanshMessageProcessor.parseDurationMinutes("7"))
        assertEquals(10, VanshMessageProcessor.parseDurationMinutes("25"))
        assertEquals(10, VanshMessageProcessor.parseDurationMinutes("abc"))

        assertTrue(VanshMessageProcessor.isActive(defaultMsg, now + 9 * 60_000L))
        assertFalse(VanshMessageProcessor.isActive(defaultMsg, now + 10 * 60_000L))
    }

    @Test
    fun testMessageCreatesActiveCardAndReplacesId() {
        val first = VanshMessageProcessor.createTestMessage("Hello Kumkum", nowMillis = 1000L, minutes = 8)
        val second = VanshMessageProcessor.createTestMessage("Miss you", nowMillis = 2000L, minutes = 8)
        assertTrue(first.id != second.id)
        assertEquals(1000L + 8 * 60_000L, first.expiresAtMillis)
    }
}
