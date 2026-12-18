package com.v2ray.ang.fmt

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.idnHost
import com.v2ray.ang.extension.nullIfBlank
import com.v2ray.ang.util.Utils
import java.net.URI

/**
 * snell://psk@host:port?version=&obfs=&obfs-host=&udp= has no upstream standard; it is the form
 * subscription converters and 3x-ui emit, where an absent udp means off.
 */
object SnellFmt : FmtBase() {
    val obfsModes = listOf("", "http", "tls")
    val versions = listOf(1, 2, 3, 4, 5)

    fun parse(str: String): ProfileItem {
        val config = ProfileItem.create(EConfigType.SNELL)
        val uri = URI(Utils.fixIllegalUrl(str))
        config.remarks = Utils.decodeURIComponent(uri.rawFragment.orEmpty()).ifEmpty { "none" }
        config.server = uri.idnHost
        config.serverPort = uri.port.toString()
        config.password = Utils.decodeURIComponent(uri.rawUserInfo.orEmpty())
        if (!uri.rawQuery.isNullOrEmpty()) {
            val query = getQueryParam(uri)
            config.snellVersion = query["version"]?.toIntOrNull()
            config.obfs = query["obfs"]?.nullIfBlank()
            config.obfsHost = query["obfs-host"]?.nullIfBlank()
            config.udp = query["udp"] == "true" || query["udp"] == "1"
        }
        return config
    }

    fun toUri(config: ProfileItem): String {
        val dicQuery = HashMap<String, String>()
        config.snellVersion?.let { dicQuery["version"] = it.toString() }
        config.obfs?.nullIfBlank()?.let { mode ->
            dicQuery["obfs"] = mode
            config.obfsHost?.nullIfBlank()?.let { dicQuery["obfs-host"] = it }
        }
        if (config.udp == true) {
            dicQuery["udp"] = "true"
        }
        return toUri(config, config.password, dicQuery)
    }
}
