package com.v2ray.ang.handler

import java.net.URLDecoder

/**
 * Turns text another app hands over into the share links to import.
 */
object ExternalImportText {
    /**
     * Shared text is the link itself and is returned untouched. A deep link's `url` parameter, which
     * Uri.getQueryParameter has decoded once, gets one more RFC 3986 decode that keeps '+' literal,
     * so naive+https:// survives. Throws IllegalArgumentException for a malformed escape.
     */
    fun decode(text: String, fromDeepLink: Boolean): String {
        if (!fromDeepLink) return text
        return URLDecoder.decode(text.replace("+", "%2B"), Charsets.UTF_8.name())
    }
}
