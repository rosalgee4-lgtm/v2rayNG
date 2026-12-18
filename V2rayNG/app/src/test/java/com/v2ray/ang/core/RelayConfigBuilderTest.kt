package com.v2ray.ang.core

import com.google.gson.JsonParser
import com.v2ray.ang.AppConfig
import com.v2ray.ang.fmt.AnytlsFmt
import com.v2ray.ang.fmt.JuicityFmt
import com.v2ray.ang.fmt.NaiveFmt
import com.v2ray.ang.fmt.SnellFmt
import com.v2ray.ang.fmt.VlessFmt
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RelayConfigBuilderTest {

    @Test
    fun outboundChainsToTheRelayWithItsCredentials() {
        val relay = RelayConfigBuilder.build(SnellFmt.parse("snell://psk@relay.example.com:8443?version=4"), 23456)!!
        val config = JsonParser.parseString(relay.config).asJsonObject

        assertEquals("socks", relay.outbound.protocol)
        assertEquals(AppConfig.LOOPBACK, relay.outbound.settings?.address)
        assertEquals(23456, relay.outbound.settings?.port)
        assertEquals(23456, config["listenPort"].asInt)
        assertEquals(config["socksUser"].asString, relay.outbound.settings?.user)
        assertEquals(config["socksPass"].asString, relay.outbound.settings?.pass)
    }

    @Test
    fun eachBuildGetsFreshCredentials() {
        val profile = SnellFmt.parse("snell://psk@relay.example.com:8443?version=4")
        val first = RelayConfigBuilder.build(profile, 1)!!.outbound.settings
        val second = RelayConfigBuilder.build(profile, 1)!!.outbound.settings

        assertNotEquals(first?.pass, second?.pass)
    }

    @Test
    fun anytlsRealityCarriesItsKeys() {
        val profile = AnytlsFmt.parse("anytls://secret@relay.example.com:443/?fp=chrome&pbk=KEY&security=reality&sid=ab&sni=www.example.com")
        val config = JsonParser.parseString(RelayConfigBuilder.build(profile, 1)!!.config).asJsonObject

        assertEquals("anytls", config["protocol"].asString)
        assertEquals("reality", config["security"].asString)
        assertEquals("KEY", config["realityPublicKey"].asString)
        assertEquals("ab", config["realityShortId"].asString)
        assertEquals("www.example.com", config["sni"].asString)
        assertTrue(config["udp"].asBoolean)
    }

    @Test
    fun anytlsAlpnBecomesAList() {
        val profile = AnytlsFmt.parse("anytls://secret@relay.example.com:443/?alpn=h2%2Chttp%2F1.1&security=tls")
        val alpn = JsonParser.parseString(RelayConfigBuilder.build(profile, 1)!!.config).asJsonObject["alpn"].asJsonArray

        assertEquals(listOf("h2", "http/1.1"), alpn.map { it.asString })
    }

    @Test
    fun naiveHasNoUdpAndKeepsTheUser() {
        val profile = NaiveFmt.parse("naive+https://user:pass@relay.example.com:443/?sni=relay.example.com")
        val config = JsonParser.parseString(RelayConfigBuilder.build(profile, 1)!!.config).asJsonObject

        assertEquals("naive", config["protocol"].asString)
        assertEquals("user", config["username"].asString)
        assertFalse(config["udp"].asBoolean)
    }

    @Test
    fun juicityDefaultsToBbr() {
        val profile = JuicityFmt.parse("juicity://a0000000-0000-4000-8000-000000000001:pw@relay.example.com:443?sni=s")
        val config = JsonParser.parseString(RelayConfigBuilder.build(profile, 1)!!.config).asJsonObject

        assertEquals("bbr", config["congestionControl"].asString)
        assertEquals("a0000000-0000-4000-8000-000000000001", config["username"].asString)
    }

    @Test
    fun snellUdpFollowsTheLinkAndVersion() {
        val on = JsonParser.parseString(RelayConfigBuilder.build(SnellFmt.parse("snell://p@h.example.com:1?udp=true&version=4&obfs=tls&obfs-host=bing.com"), 1)!!.config).asJsonObject
        val v2 = JsonParser.parseString(RelayConfigBuilder.build(SnellFmt.parse("snell://p@h.example.com:1?udp=true&version=2"), 1)!!.config).asJsonObject

        assertTrue(on["udp"].asBoolean)
        assertEquals("tls", on["snellObfs"].asString)
        assertEquals("bing.com", on["snellObfsHost"].asString)
        assertFalse(v2["udp"].asBoolean)
    }

    @Test
    fun otherProtocolsAreNotRelayed() {
        assertNull(RelayConfigBuilder.build(VlessFmt.parse("vless://a0000000-0000-4000-8000-000000000001@h.example.com:443?security=tls")!!, 1))
    }
}
