package com.mercadopago.android.point_smartapp_demo.app.view.refunds

import com.mercadolibre.android.point_integration_sdk.nativesdk.refund.provider.RefundRequest

internal fun parseSdkRefundInput(
    paymentId: String,
    amountText: String,
    idempotencyKey: String,
): RefundRequest? {
    val amount = if (amountText.isEmpty()) {
        null
    } else {
        amountText.trim().toBigDecimalOrNull() ?: return null
    }
    return RefundRequest(
        paymentId = paymentId.trim(),
        amount = amount,
        idempotencyKey = idempotencyKey.takeIf { it.isNotEmpty() }?.trim(),
    )
}
