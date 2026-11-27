package com.mercadopago.android.point_smartapp_demo.app.view.payment.launcher

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.mercadolibre.android.point_integration_sdk.nativesdk.payment.data.PayerEntityType
import com.mercadopago.android.point_smartapp_demo.app.R
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoDropdown
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoField
import com.mercadopago.android.point_smartapp_demo.app.view.ui.DemoSecondaryButton

private val payerEntityTypesByName = PayerEntityType.values().associateBy { it.name }

@Composable
internal fun MluPaymentOptions(
    expanded: Boolean,
    onToggle: () -> Unit,
    ticketNumber: String,
    onTicketNumberChange: (String) -> Unit,
    payerEntityType: PayerEntityType?,
    onPayerEntityTypeChange: (PayerEntityType?) -> Unit,
) {
    DemoSecondaryButton(
        text = stringResource(
            if (expanded) R.string.point_smartapp_demo_app_hide_mlu_options
            else R.string.point_smartapp_demo_app_show_mlu_options,
        ),
        onClick = onToggle,
    )
    if (expanded) {
        Text(
            text = stringResource(R.string.point_smartapp_demo_app_mlu_options_help),
            style = MaterialTheme.typography.bodySmall,
        )
        DemoField(
            label = stringResource(R.string.point_smartapp_demo_app_lab_ticket_number),
            value = ticketNumber,
            onValueChange = onTicketNumberChange,
            keyboardType = KeyboardType.Number,
        )
        val notSet = stringResource(R.string.point_smartapp_demo_app_payment_option_not_set)
        DemoDropdown(
            label = stringResource(R.string.point_smartapp_demo_app_lab_payer_entity_type),
            selected = payerEntityType?.name ?: notSet,
            options = listOf(notSet) + payerEntityTypesByName.keys,
            onSelected = { onPayerEntityTypeChange(payerEntityTypesByName[it]) },
        )
    }
}
