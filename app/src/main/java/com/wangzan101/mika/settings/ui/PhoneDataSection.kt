package com.wangzan101.mika.settings.ui

import androidx.compose.runtime.Composable
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.wangzan101.mika.R
import com.wangzan101.mika.ui.components.ListRow

/**
 * Phone-data access is deliberately not granted by connecting the helper.
 * Open Android's app-permissions page so the user can grant or revoke categories; operation gates remain least-privilege.
 */
@Composable
fun PhoneDataRow(helperReady: Boolean, onOpenHelper: () -> Unit) {
    val context = LocalContext.current
    ListRow(
        com.wangzan101.mika.ui.theme.MikaIcons.Data,
        stringResource(R.string.phone_data_group),
        stringResource(R.string.phone_data_needs_helper),
        onClick = {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
            }
            context.startActivity(intent)
        },
        modifier = Modifier.testTag("phone-data"),
    )
}
