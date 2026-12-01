package com.mercadopago.android.point_smartapp_demo.app.view.payment.models

import com.mercadolibre.android.point_integration_sdk.nativesdk.payment.data.PayerCondition
import com.mercadolibre.android.point_integration_sdk.nativesdk.payment.data.Tax

internal fun PayerCondition.toTaxes() = listOf(Tax(this))
