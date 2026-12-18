package com.v2ray.ang.ui.mobile.server

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.fmt.JuicityFmt
import com.v2ray.ang.ui.mobile.compose.FormDropdownField
import com.v2ray.ang.ui.mobile.compose.FormTextField
import com.v2ray.ang.ui.mobile.compose.SettingsSwitchItem
import java.util.UUID

class ServerJuicityActivity : BaseServerActivity() {

    override val serverConfigType: EConfigType = EConfigType.JUICITY

    @Composable
    override fun ScreenContent() {
        val uiState = rememberSaveable(saver = ServerUiState.Saver) {
            ServerUiState.from(initialConfig = initialConfig)
        }.apply {
            configType = serverConfigType
            if (congestionControl.isBlank()) congestionControl = JuicityFmt.congestionControls.first()
        }

        ServerEditorScaffold(
            title = serverConfigType.toString(),
            onSaveClick = { saveServer(uiState) }
        ) {
            CommonBasicFields(uiState)
            FormTextField(stringResource(R.string.server_lab_id), uiState.username, { uiState.username = it })
            FormTextField(
                label = stringResource(R.string.server_lab_id3),
                value = uiState.password,
                onValueChange = { uiState.password = it },
                isError = uiState.isPasswordError
            )
            FormDropdownField(
                label = stringResource(R.string.server_lab_congestion_control),
                value = uiState.congestionControl,
                options = JuicityFmt.congestionControls,
                onValueChange = { uiState.congestionControl = it }
            )
            FormTextField(stringResource(R.string.server_lab_sni), uiState.sni, { uiState.sni = it })
            SettingsSwitchItem(
                title = stringResource(R.string.server_lab_allow_insecure),
                checked = uiState.allowInsecure,
                onCheckedChange = { uiState.allowInsecure = it }
            )
        }
    }

    override fun validateProtocolConfig(config: ProfileItem): Boolean {
        val uuid = config.username.orEmpty()
        val isUuid = uuid.length == 36 && runCatching { UUID.fromString(uuid) }.isSuccess
        if (config.password.isNullOrBlank() || !isUuid) return false
        config.security = AppConfig.TLS
        return true
    }
}
