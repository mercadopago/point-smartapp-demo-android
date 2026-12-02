package com.mercadopago.android.point_smartapp_demo.app.view.payment.launcher

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mercadopago.android.point_smartapp_demo.app.R

internal enum class FiscalSite(val labelResId: Int) {
    MLC(R.string.point_smartapp_demo_app_fiscal_options_mlc),
    MLU(R.string.point_smartapp_demo_app_fiscal_options_mlu),
}

@Composable
internal fun FiscalSiteSelector(
    selectedSite: FiscalSite?,
    showMlu: Boolean = true,
    onSiteSelected: (FiscalSite) -> Unit,
) {
    val sites = if (showMlu) FiscalSite.values().asList() else listOf(FiscalSite.MLC)
    val selectedIndex = sites.indexOf(selectedSite)
    Box {
        TabRow(
            selectedTabIndex = selectedIndex.coerceAtLeast(0),
            indicator = { positions ->
                if (selectedIndex >= 0) {
                    TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(positions[selectedIndex]))
                }
            },
        ) {
            sites.forEach { site ->
                Tab(
                    selected = selectedSite == site,
                    onClick = { onSiteSelected(site) },
                    text = { Text(stringResource(site.labelResId)) },
                )
            }
        }
        if (showMlu) {
            VerticalDivider(
                modifier = Modifier
                    .align(Alignment.Center)
                    .height(28.dp),
            )
        }
    }
}
