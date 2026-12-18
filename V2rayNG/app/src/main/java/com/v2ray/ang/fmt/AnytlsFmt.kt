package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.idnHost
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.util.Utils
import java.net.URI

/**
 * anytls://password@host[:port]/?sni=&insecure=&security=tls|reality&pbk=&sid=&fp=&alpn=
 * (anytls-go's URI scheme plus the REALITY keys v2ray-style clients and 3x-ui use).
 */
object AnytlsFmt : FmtBase() {
    fun parse(str: String): ProfileItem {
        val config = ProfileItem.create(EConfigType.ANYTLS)
        val uri = URI(Utils.fixIllegalUrl(str))
        config.remarks = Utils.decodeURIComponent(uri.rawFragment.orEmpty()).ifEmpty { "none" }
        config.server = uri.idnHost
        config.serverPort = (if (uri.port == -1) AppConfig.DEFAULT_PORT else uri.port).toString()
        config.password = Utils.decodeURIComponent(uri.rawUserInfo.orEmpty())
        config.security = AppConfig.TLS
        if (!uri.rawQuery.isNullOrEmpty()) {
            val query = getQueryParam(uri)
            if (query["security"] == AppConfig.REALITY) {
                config.security = AppConfig.REALITY
            }
            config.sni = query["sni"]
            config.alpn = query["alpn"]
            config.fingerPrint = query["fp"]
            config.publicKey = query["pbk"]
            config.shortId = query["sid"]
            config.insecure = query["insecure"] == "1" || query["allowInsecure"] == "1"
        }
        return config
    }

    fun toUri(config: ProfileItem): String {
        val dicQuery = HashMap<String, String>()
        dicQuery["security"] = if (config.security == AppConfig.REALITY) AppConfig.REALITY else AppConfig.TLS
        config.sni?.nullIfBlank()?.let { dicQuery["sni"] = it }
        config.alpn?.nullIfBlank()?.let { dicQuery["alpn"] = it }
        config.fingerPrint?.nullIfBlank()?.let { dicQuery["fp"] = it }
        if (config.security == AppConfig.REALITY) {
            config.publicKey?.nullIfBlank()?.let { dicQuery["pbk"] = it }
            config.shortId?.nullIfBlank()?.let { dicQuery["sid"] = it }
        } else {
            dicQuery["insecure"] = if (config.insecure == true) "1" else "0"
        }
        return toUri(config, config.password, dicQuery)
    }
}
