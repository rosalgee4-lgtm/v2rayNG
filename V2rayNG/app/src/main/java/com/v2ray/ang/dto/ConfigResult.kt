package com.v2ray.ang.dto

data class ConfigResult(
    var status: Boolean,
    var guid: String? = null,
    var content: String = "",
    var errorMessage: String = "",
    /** Relay configs the core content chains to; each must be running before the core starts. */
    var relays: List<String> = emptyList(),
)

