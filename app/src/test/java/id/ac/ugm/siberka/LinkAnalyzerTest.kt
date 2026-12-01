package id.ac.ugm.siberka

import id.ac.ugm.siberka.domain.Level
import id.ac.ugm.siberka.domain.LinkAnalyzer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LinkAnalyzerTest {
    @Test fun officialBankHttpsIsSafe() {
        assertEquals(Level.AMAN, LinkAnalyzer.analyze("https://www.bca.co.id").level)
    }

    @Test fun contohDiFigmaBerbahaya() {
        val v = LinkAnalyzer.analyze("http://bank-verifikasi./login")
        assertEquals(Level.BAHAYA, v.level)
        assertTrue(v.reasons.any { it.contains("HTTPS") })
        assertTrue(v.reasons.any { it.contains("pancingan") })
    }

    @Test fun shortenerAloneIsWaspada() {
        assertEquals(Level.WASPADA, LinkAnalyzer.analyze("https://bit.ly/abc123").level)
    }

    @Test fun oddTldAndIpDetected() {
        assertEquals(Level.WASPADA, LinkAnalyzer.analyze("https://promo-murah.xyz/").level)
        assertEquals(Level.WASPADA, LinkAnalyzer.analyze("https://192.168.10.5/").level)
    }

    @Test fun trimsAndIgnoresCase() {
        assertEquals(Level.BAHAYA, LinkAnalyzer.analyze("  HTTP://BRI-HADIAH.TK/klaim ").level)
    }
}
