package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.idnHost
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.util.Utils
import java.net.URI

/**
 * juicity://uuid:password@host:port?sni=&allow_insecure=&congestion_control= (Juicity's own scheme).
 */
object JuicityFmt : FmtBase() {
    val congestionControls = listOf("bbr", "cubic", "new_reno")

    fun parse(str: String): ProfileItem {
        val config = ProfileItem.create(EConfigType.JUICITY)
        val uri = URI(Utils.fixIllegalUrl(str))
        config.remarks = Utils.decodeURIComponent(uri.rawFragment.orEmpty()).ifEmpty { "none" }
        config.server = uri.idnHost
        config.serverPort = uri.port.toString()
        val userInfo = uri.rawUserInfo.orEmpty()
        config.username = Utils.decodeURIComponent(userInfo.substringBefore(':'))
        config.password = Utils.decodeURIComponent(userInfo.substringAfter(':', ""))
        config.security = AppConfig.TLS
        if (!uri.rawQuery.isNullOrEmpty()) {
            val query = getQueryParam(uri)
            config.sni = query["sni"]
            config.insecure = query["allow_insecure"] == "1" || query["insecure"] == "1"
            config.congestionControl = query["congestion_control"]?.nullIfBlank()
        }
        return config
    }

    fun toUri(config: ProfileItem): String {
        val dicQuery = HashMap<String, String>()
        config.sni?.nullIfBlank()?.let { dicQuery["sni"] = it }
        dicQuery["allow_insecure"] = if (config.insecure == true) "1" else "0"
        config.congestionControl?.nullIfBlank()?.let { dicQuery["congestion_control"] = it }
        val userInfo = "${Utils.encodeURIComponent(config.username.orEmpty())}:${Utils.encodeURIComponent(config.password.orEmpty())}"
        return toUriRawUserInfo(config, userInfo, dicQuery)
    }
}
