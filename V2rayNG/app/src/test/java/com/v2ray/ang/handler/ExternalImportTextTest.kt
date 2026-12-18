package com.v2ray.ang.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ExternalImportTextTest {

    @Test
    fun sharedNaiveLinkKeepsItsPlus() {
        val link = "naive+https://user:pass@relay.example.com:443/?sni=relay.example.com#n"

        assertEquals(link, ExternalImportText.decode(link, fromDeepLink = false))
    }

    @Test
    fun sharedLinkKeepsItsPercentEscapes() {
        // Shared text is the link itself; decoding it would turn %3A into a ':' that splits the user info.
        val link = "juicity://a0000000-0000-4000-8000-000000000001:dev%3Asecret@relay.example.com:443?sni=s#node%20a"

        assertEquals(link, ExternalImportText.decode(link, fromDeepLink = false))
    }

    @Test
    fun deepLinkParameterKeepsItsPlus() {
        // Uri.getQueryParameter has decoded %2B to '+'; the second pass must not turn it into a space.
        assertEquals(
            "naive+https://user:pass@relay.example.com:443/#n",
            ExternalImportText.decode("naive+https://user:pass@relay.example.com:443/#n", fromDeepLink = true)
        )
    }

    @Test
    fun deepLinkParameterIsDecodedOnceMore() {
        assertEquals(
            "vless://id@example.com:443?type=ws&path=/ws#node a",
            ExternalImportText.decode("vless%3A%2F%2Fid%40example.com%3A443%3Ftype%3Dws%26path%3D%2Fws%23node%20a", fromDeepLink = true)
        )
    }

    @Test
    fun malformedDeepLinkParameterIsRejected() {
        assertThrows(IllegalArgumentException::class.java) {
            ExternalImportText.decode("vless%3", fromDeepLink = true)
        }
    }
}
