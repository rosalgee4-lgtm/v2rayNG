package com.v2ray.ang.core

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.V2rayConfig.OutboundBean
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.isRelayType
import com.v2ray.ang.extension.nullIfBlank
import java.util.UUID

/**
 * Xray-core does not speak AnyTLS, NaiveProxy, Juicity or Snell, so such a profile becomes a
 * native loopback relay plus a socks outbound to it; the relay JSON is read by libv2ray.
 */
object RelayConfigBuilder {

    data class Relay(val outbound: OutboundBean, val config: String)

    fun build(profile: ProfileItem, listenPort: Int): Relay? {
        if (!profile.configType.isRelayType()) return null
        val serverPort = profile.serverPort?.toIntOrNull() ?: return null
        if (profile.server.isNullOrBlank() || profile.password.isNullOrEmpty()) return null
        // Per-start credentials keep other apps on the device off the loopback listener.
        val socksUser = UUID.randomUUID().toString()
        val socksPass = UUID.randomUUID().toString()

        val json = JsonObject().apply {
            addProperty("protocol", protocolName(profile.configType))
            addProperty("server", profile.server)
            addProperty("port", serverPort)
            profile.username?.nullIfBlank()?.let { addProperty("username", it) }
            addProperty("password", profile.password)
            addProperty("sni", profile.sni?.nullIfBlank() ?: "")
            addProperty("insecure", profile.insecure == true)
            addProperty("listenPort", listenPort)
            addProperty("socksUser", socksUser)
            addProperty("socksPass", socksPass)
            addProperty("udp", supportsUdp(profile))
            when (profile.configType) {
                EConfigType.ANYTLS -> {
                    addProperty("security", if (profile.security == AppConfig.REALITY) AppConfig.REALITY else AppConfig.TLS)
                    profile.fingerPrint?.nullIfBlank()?.let { addProperty("fingerprint", it) }
                    profile.publicKey?.nullIfBlank()?.let { addProperty("realityPublicKey", it) }
                    profile.shortId?.nullIfBlank()?.let { addProperty("realityShortId", it) }
                    profile.alpn?.nullIfBlank()?.let { alpn ->
                        add("alpn", JsonArray().apply { alpn.split(',').map { it.trim() }.filter { it.isNotEmpty() }.forEach { add(it) } })
                    }
                }

                EConfigType.NAIVE -> profile.fingerPrint?.nullIfBlank()?.let { addProperty("fingerprint", it) }
                EConfigType.JUICITY -> addProperty("congestionControl", profile.congestionControl?.nullIfBlank() ?: "bbr")
                EConfigType.SNELL -> {
                    profile.snellVersion?.let { addProperty("snellVersion", it) }
                    profile.obfs?.nullIfBlank()?.let { addProperty("snellObfs", it) }
                    profile.obfsHost?.nullIfBlank()?.let { addProperty("snellObfsHost", it) }
                }

                else -> {}
            }
        }

        val outbound = OutboundBean(
            protocol = EConfigType.SOCKS.name.lowercase(),
            settings = OutboundBean.OutSettingsBean(
                address = AppConfig.LOOPBACK,
                port = listenPort,
                level = AppConfig.DEFAULT_LEVEL,
                user = socksUser,
                pass = socksPass,
            ),
        )
        return Relay(outbound, json.toString())
    }

    private fun protocolName(type: EConfigType): String = when (type) {
        EConfigType.ANYTLS -> "anytls"
        EConfigType.NAIVE -> "naive"
        EConfigType.JUICITY -> "juicity"
        else -> "snell"
    }

    // NaiveProxy is TCP only; Snell carries UDP from v3 when the server enables it.
    private fun supportsUdp(profile: ProfileItem): Boolean = when (profile.configType) {
        EConfigType.ANYTLS, EConfigType.JUICITY -> true
        EConfigType.SNELL -> profile.udp == true && (profile.snellVersion ?: 1) >= 3
        else -> false
    }
}
