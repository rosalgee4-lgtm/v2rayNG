package com.v2ray.ang.fmt

import com.v2ray.ang.AppConfig
import com.v2ray.ang.enums.EConfigType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

// Link shapes are the ones 3x-ui's subscription service emits for each protocol.
class RelayFmtTest {

    @Test
    fun anytlsTlsLinkFromThePanel() {
        val profile = AnytlsFmt.parse(
            "anytls://p%3Aw%20d@relay.example.com:8443/?alpn=h2%2Chttp%2F1.1&fp=chrome&insecure=1&security=tls&sni=sni.example.com#node%20a"
        )

        assertEquals(EConfigType.ANYTLS, profile.configType)
        assertEquals("p:w d", profile.password)
        assertEquals("relay.example.com", profile.server)
        assertEquals("8443", profile.serverPort)
        assertEquals(AppConfig.TLS, profile.security)
        assertEquals("sni.example.com", profile.sni)
        assertEquals("h2,http/1.1", profile.alpn)
        assertEquals("chrome", profile.fingerPrint)
        assertEquals(true, profile.insecure)
        assertEquals("node a", profile.remarks)
    }

    @Test
    fun anytlsRealityLinkFromThePanel() {
        val profile = AnytlsFmt.parse(
            "anytls://secret@relay.example.com:443/?fp=chrome&pbk=byYutNNF3VOlprIsdtyLfhVPjtR9myb0gjC-Fnzrhyk&security=reality&sid=0123456789abcdef&sni=www.example.com&support-x25519mlkem768=true#r"
        )

        assertEquals(AppConfig.REALITY, profile.security)
        assertEquals("byYutNNF3VOlprIsdtyLfhVPjtR9myb0gjC-Fnzrhyk", profile.publicKey)
        assertEquals("0123456789abcdef", profile.shortId)
        assertEquals("www.example.com", profile.sni)
    }

    @Test
    fun anytlsWithoutPortUses443() {
        assertEquals("443", AnytlsFmt.parse("anytls://secret@example.com/?sni=example.com").serverPort)
    }

    @Test
    fun naiveLinkFromThePanel() {
        val profile = NaiveFmt.parse(
            "naive+https://a0000000-0000-4000-8000-000000000001:dev%3Asecret@relay.example.com:443/?sni=relay.example.com#n"
        )

        assertEquals(EConfigType.NAIVE, profile.configType)
        assertEquals("a0000000-0000-4000-8000-000000000001", profile.username)
        assertEquals("dev:secret", profile.password)
        assertEquals("relay.example.com", profile.sni)
        assertEquals(AppConfig.TLS, profile.security)
    }

    @Test
    fun juicityLinkFromThePanel() {
        val profile = JuicityFmt.parse(
            "juicity://a0000000-0000-4000-8000-000000000001:dev%3Asecret@[2001:db8::1]:8443?allow_insecure=1&congestion_control=bbr&sni=relay.example.com#j"
        )

        assertEquals(EConfigType.JUICITY, profile.configType)
        assertEquals("a0000000-0000-4000-8000-000000000001", profile.username)
        assertEquals("dev:secret", profile.password)
        assertEquals("2001:db8::1", profile.server)
        assertEquals("8443", profile.serverPort)
        assertEquals(true, profile.insecure)
        assertEquals("bbr", profile.congestionControl)
    }

    @Test
    fun snellLinkFromThePanel() {
        val profile = SnellFmt.parse("snell://p%3Ask@relay.example.com:8443?obfs=http&obfs-host=bing.com&udp=true&version=5#s")

        assertEquals(EConfigType.SNELL, profile.configType)
        assertEquals("p:sk", profile.password)
        assertEquals(5, profile.snellVersion)
        assertEquals("http", profile.obfs)
        assertEquals("bing.com", profile.obfsHost)
        assertEquals(true, profile.udp)
    }

    @Test
    fun snellWithoutUdpLeavesItOff() {
        // The panel writes udp only when it is on; converters read its absence as off.
        val profile = SnellFmt.parse("snell://psk@relay.example.com:8443?version=4")

        assertEquals(4, profile.snellVersion)
        assertEquals(false, profile.udp)
        assertNull(profile.obfs)
    }

    @Test
    fun everyRelayLinkRoundTrips() {
        val links = listOf(
            AppConfig.ANYTLS to "anytls://p%3Aw@relay.example.com:8443/?fp=chrome&pbk=key&security=reality&sid=ab&sni=sni.example.com#a",
            AppConfig.NAIVE to "naive+https://user:p%3Aw@relay.example.com:443/?sni=sni.example.com#n",
            AppConfig.JUICITY to "juicity://a0000000-0000-4000-8000-000000000001:p%3Aw@relay.example.com:443?allow_insecure=0&congestion_control=cubic&sni=s.example.com#j",
            AppConfig.SNELL to "snell://p%3Aw@relay.example.com:8443?obfs=tls&obfs-host=bing.com&udp=true&version=4#s",
        )
        for ((scheme, link) in links) {
            val parse: (String) -> com.v2ray.ang.dto.entities.ProfileItem = when (scheme) {
                AppConfig.ANYTLS -> AnytlsFmt::parse
                AppConfig.NAIVE -> NaiveFmt::parse
                AppConfig.JUICITY -> JuicityFmt::parse
                else -> SnellFmt::parse
            }
            val toUri: (com.v2ray.ang.dto.entities.ProfileItem) -> String = when (scheme) {
                AppConfig.ANYTLS -> AnytlsFmt::toUri
                AppConfig.NAIVE -> NaiveFmt::toUri
                AppConfig.JUICITY -> JuicityFmt::toUri
                else -> SnellFmt::toUri
            }
            val original = parse(link)
            val again = parse(scheme + toUri(original))
            assertEquals(original.copy(addedTime = 0), again.copy(addedTime = 0), link)
        }
    }
}
