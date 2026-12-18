package com.v2ray.ang.ui.mobile.server

import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.stringResource
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.ui.mobile.compose.FormDropdownField
import com.v2ray.ang.ui.mobile.compose.FormTextField
import com.v2ray.ang.ui.mobile.compose.SettingsSwitchItem

class ServerAnytlsActivity : BaseServerActivity() {

    override val serverConfigType: EConfigType = EConfigType.ANYTLS

    @Composable
    override fun ScreenContent() {
        val uiState = rememberSaveable(saver = ServerUiState.Saver) {
            ServerUiState.from(initialConfig = initialConfig)
        }.apply {
            configType = serverConfigType
            if (streamSecurity.isBlank()) streamSecurity = AppConfig.TLS
        }

        ServerEditorScaffold(
            title = serverConfigType.toString(),
            onSaveClick = { saveServer(uiState) }
        ) {
            CommonBasicFields(uiState)
            AnytlsProtocolFields(uiState)
        }
    }

    override fun validateProtocolConfig(config: ProfileItem): Boolean {
        if (config.password.isNullOrBlank()) return false
        if (config.security != AppConfig.REALITY) config.security = AppConfig.TLS
        return config.security != AppConfig.REALITY || !config.publicKey.isNullOrBlank()
    }

    @Composable
    private fun AnytlsProtocolFields(state: ServerUiState) {
        FormTextField(
            label = stringResource(R.string.server_lab_id3),
            value = state.password,
            onValueChange = { state.password = it },
            isError = state.isPasswordError
        )
        FormDropdownField(
            label = stringResource(R.string.server_lab_security),
            value = state.streamSecurity,
            options = listOf(AppConfig.TLS, AppConfig.REALITY),
            onValueChange = { state.streamSecurity = it }
        )
        FormTextField(stringResource(R.string.server_lab_sni), state.sni, { state.sni = it })
        FormTextField(stringResource(R.string.server_lab_stream_fingerprint), state.fingerPrint, { state.fingerPrint = it }, placeholder = "chrome")
        if (state.streamSecurity == AppConfig.REALITY) {
            FormTextField(stringResource(R.string.server_lab_public_key), state.publicKeyReality, { state.publicKeyReality = it })
            FormTextField(stringResource(R.string.server_lab_short_id), state.shortId, { state.shortId = it })
        } else {
            FormTextField(stringResource(R.string.server_lab_stream_alpn), state.alpn, { state.alpn = it })
            SettingsSwitchItem(
                title = stringResource(R.string.server_lab_allow_insecure),
                checked = state.allowInsecure,
                onCheckedChange = { state.allowInsecure = it }
            )
        }
    }
}
