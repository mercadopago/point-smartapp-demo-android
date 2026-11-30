package com.mercadopago.android.point_smartapp_demo.app.view.payment.launcher

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mercadolibre.android.point_integration_sdk.nativesdk.payment.data.PayerCondition
import com.mercadopago.android.point_smartapp_demo.app.R
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoDropdown

private val payerConditionsByName = PayerCondition.values().associateBy { it.name }

@Composable
internal fun MlcPaymentOptions(
    payerCondition: PayerCondition?,
    onPayerConditionChange: (PayerCondition?) -> Unit,
) {
    val notSet = stringResource(R.string.point_smartapp_demo_app_payment_option_not_set)
    DemoDropdown(
        label = stringResource(R.string.point_smartapp_demo_app_lab_tax),
        selected = payerCondition?.name ?: notSet,
        options = listOf(notSet) + payerConditionsByName.keys,
        onSelected = { onPayerConditionChange(payerConditionsByName[it]) },
    )
}
