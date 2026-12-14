package com.wangzan101.mika.settings.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.ListRow

/**
 * Phone-data access is deliberately not granted by connecting the helper.
 * Keep this row informational until per-category consent controls are available.
 */
@Composable
fun PhoneDataRow(helperReady: Boolean, onOpenHelper: () -> Unit) {
    ListRow(
        com.wangzan101.mika.ui.theme.MikaIcons.Data,
        stringResource(R.string.phone_data_group),
        stringResource(R.string.phone_data_needs_helper),
        onClick = null,
        modifier = Modifier.testTag("phone-data"),
    )
}
