package com.v2ray.ang.ui.mobile.server

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.fmt.SnellFmt
import com.v2ray.ang.ui.mobile.compose.FormDropdownField
import com.v2ray.ang.ui.mobile.compose.FormTextField
import com.v2ray.ang.ui.mobile.compose.SettingsSwitchItem

class ServerSnellActivity : BaseServerActivity() {

    override val serverConfigType: EConfigType = EConfigType.SNELL

    @Composable
    override fun ScreenContent() {
        val uiState = rememberSaveable(saver = ServerUiState.Saver) {
            ServerUiState.from(initialConfig = initialConfig)
        }.apply {
            configType = serverConfigType
            if (snellVersion.isBlank()) snellVersion = "4"
        }
        val noObfs = stringResource(R.string.server_snell_obfs_none)

        ServerEditorScaffold(
            title = serverConfigType.toString(),
            onSaveClick = { saveServer(uiState) }
        ) {
            CommonBasicFields(uiState)
            FormTextField(
                label = stringResource(R.string.server_lab_id3),
                value = uiState.password,
                onValueChange = { uiState.password = it },
                isError = uiState.isPasswordError
            )
            FormDropdownField(
                label = stringResource(R.string.server_lab_snell_version),
                value = uiState.snellVersion,
                options = SnellFmt.versions.map { it.toString() },
                onValueChange = { uiState.snellVersion = it }
            )
            FormDropdownField(
                label = stringResource(R.string.server_obfs_type),
                value = uiState.obfs.ifBlank { noObfs },
                options = SnellFmt.obfsModes.map { it.ifBlank { noObfs } },
                onValueChange = { uiState.obfs = if (it == noObfs) "" else it }
            )
            if (uiState.obfs.isNotBlank()) {
                FormTextField(stringResource(R.string.server_lab_obfs_host), uiState.obfsHost, { uiState.obfsHost = it }, placeholder = "bing.com")
            }
            SettingsSwitchItem(
                title = stringResource(R.string.server_lab_udp),
                checked = uiState.udp,
                onCheckedChange = { uiState.udp = it }
            )
        }
    }

    override fun validateProtocolConfig(config: ProfileItem): Boolean {
        config.security = null
        return !config.password.isNullOrBlank()
    }
}
