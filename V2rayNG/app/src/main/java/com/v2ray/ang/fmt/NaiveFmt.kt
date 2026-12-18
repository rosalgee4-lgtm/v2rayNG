package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.idnHost
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.util.Utils
import java.net.URI

/**
 * naive+https://user:pass@host[:port]/?sni= (DuckSoft's NaiveProxy URI scheme); HTTPS only.
 */
object NaiveFmt : FmtBase() {
    fun parse(str: String): ProfileItem {
        val config = ProfileItem.create(EConfigType.NAIVE)
        val uri = URI(Utils.fixIllegalUrl(str))
        config.remarks = Utils.decodeURIComponent(uri.rawFragment.orEmpty()).ifEmpty { "none" }
        config.server = uri.idnHost
        config.serverPort = (if (uri.port == -1) AppConfig.DEFAULT_PORT else uri.port).toString()
        // Split before decoding: a percent-encoded ':' may sit inside either half.
        val userInfo = uri.rawUserInfo.orEmpty()
        if (userInfo.contains(':')) {
            config.username = Utils.decodeURIComponent(userInfo.substringBefore(':'))
            config.password = Utils.decodeURIComponent(userInfo.substringAfter(':'))
        } else {
            config.password = Utils.decodeURIComponent(userInfo)
        }
        config.security = AppConfig.TLS
        if (!uri.rawQuery.isNullOrEmpty()) {
            config.sni = getQueryParam(uri)["sni"]
        }
        return config
    }

    fun toUri(config: ProfileItem): String {
        val dicQuery = HashMap<String, String>()
        config.sni?.nullIfBlank()?.let { dicQuery["sni"] = it }
        val userInfo = config.username?.nullIfBlank()
            ?.let { "${Utils.encodeURIComponent(it)}:${Utils.encodeURIComponent(config.password.orEmpty())}" }
            ?: Utils.encodeURIComponent(config.password.orEmpty())
        return toUriRawUserInfo(config, userInfo, dicQuery)
    }
}
