package com.mercadopago.android.point_smartapp_demo.app.view.refunds

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SdkRefundInputTest {
    @Test
    fun `empty optional fields create a total refund request`() {
        // When
        val request = requireNotNull(parseSdkRefundInput(PAYMENT_ID, EMPTY_FIELD, EMPTY_FIELD))

        // Then
        assertEquals(PAYMENT_ID, request.paymentId)
        assertNull(request.amount)
        assertNull(request.idempotencyKey)
    }

    @Test
    fun `partial refund trims whitespace around all three fields`() {
        // Given
        val paymentId = "$OUTER_WHITESPACE$PAYMENT_ID$OUTER_WHITESPACE"
        val amount = "$OUTER_WHITESPACE$PARTIAL_AMOUNT$OUTER_WHITESPACE"
        val key = "$OUTER_WHITESPACE$IDEMPOTENCY_KEY$OUTER_WHITESPACE"

        // When
        val request = requireNotNull(parseSdkRefundInput(paymentId, amount, key))

        // Then
        assertEquals(PAYMENT_ID, request.paymentId)
        assertEquals(BigDecimal(PARTIAL_AMOUNT), request.amount)
        assertEquals(IDEMPOTENCY_KEY, request.idempotencyKey)
    }

    @Test
    fun `payment ids are forwarded for host validation`() {
        // Given
        val paymentIds = listOf(EMPTY_FIELD, ZERO_AMOUNT, NON_NUMERIC_INPUT, PAYMENT_ID_WITH_INTERNAL_NEWLINE)

        // When
        val requests = paymentIds.map { requireNotNull(parseSdkRefundInput(it, EMPTY_FIELD, EMPTY_FIELD)) }

        // Then
        assertEquals(paymentIds, requests.map { it.paymentId })
    }

    @Test
    fun `unparseable amounts do not produce a refund request`() {
        // When
        val textInput = parseSdkRefundInput(PAYMENT_ID, NON_NUMERIC_INPUT, EMPTY_FIELD)
        val whitespaceInput = parseSdkRefundInput(PAYMENT_ID, OUTER_WHITESPACE, EMPTY_FIELD)

        // Then
        assertNull(textInput)
        assertNull(whitespaceInput)
    }

    @Test
    fun `zero and negative amounts are forwarded for host validation`() {
        // When
        val zero = requireNotNull(parseSdkRefundInput(PAYMENT_ID, ZERO_AMOUNT, EMPTY_FIELD))
        val negative = requireNotNull(parseSdkRefundInput(PAYMENT_ID, NEGATIVE_AMOUNT, EMPTY_FIELD))

        // Then
        assertEquals(BigDecimal.ZERO, zero.amount)
        assertEquals(BigDecimal(NEGATIVE_AMOUNT), negative.amount)
    }

    @Test
    fun `supplied keys are forwarded for host validation even if trimmed to empty`() {
        // Given
        val longKey = IDEMPOTENCY_KEY.repeat(OVERLONG_KEY_REPETITIONS)

        // When
        val spaceOnly = requireNotNull(parseSdkRefundInput(PAYMENT_ID, EMPTY_FIELD, OUTER_WHITESPACE))
        val overlong = requireNotNull(parseSdkRefundInput(PAYMENT_ID, EMPTY_FIELD, longKey))

        // Then
        assertEquals(EMPTY_FIELD, spaceOnly.idempotencyKey)
        assertEquals(longKey, overlong.idempotencyKey)
    }

    private companion object {
        const val EMPTY_FIELD = ""
        const val PAYMENT_ID = "123"
        const val PARTIAL_AMOUNT = "10.50"
        const val ZERO_AMOUNT = "0"
        const val NEGATIVE_AMOUNT = "-1"
        const val NON_NUMERIC_INPUT = "abc"
        const val OVERLONG_KEY_REPETITIONS = 256
        const val IDEMPOTENCY_KEY = "key-1"
        const val OUTER_WHITESPACE = " \t\r\n"
        const val PAYMENT_ID_WITH_INTERNAL_NEWLINE = "12\n3"
    }
}
