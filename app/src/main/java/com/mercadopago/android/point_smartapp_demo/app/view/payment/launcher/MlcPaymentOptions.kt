package com.mercadopago.android.point_smartapp_demo.app.view.payment.launcher

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.mercadolibre.android.point_integration_sdk.nativesdk.payment.data.PayerCondition
import com.mercadopago.android.point_smartapp_demo.app.R
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoDropdown
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoSecondaryButton

private val payerConditionsByName = PayerCondition.values().associateBy { it.name }

@Composable
internal fun MlcPaymentOptions(
    expanded: Boolean,
    onToggle: () -> Unit,
    payerCondition: PayerCondition?,
    onPayerConditionChange: (PayerCondition?) -> Unit,
) {
    DemoSecondaryButton(
        text = stringResource(
            if (expanded) R.string.point_smartapp_demo_app_hide_mlc_options
            else R.string.point_smartapp_demo_app_show_mlc_options,
        ),
        onClick = onToggle,
    )
    if (expanded) {
        val notSet = stringResource(R.string.point_smartapp_demo_app_payment_option_not_set)
        DemoDropdown(
            label = stringResource(R.string.point_smartapp_demo_app_lab_tax),
            selected = payerCondition?.name ?: notSet,
            options = listOf(notSet) + payerConditionsByName.keys,
            onSelected = { onPayerConditionChange(payerConditionsByName[it]) },
        )
    }
}
