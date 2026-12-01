package id.ac.ugm.siberka

import id.ac.ugm.siberka.domain.ApkAnalyzer
import id.ac.ugm.siberka.domain.Level
import org.junit.Assert.assertEquals
import org.junit.Test

class ApkAnalyzerTest {
    @Test fun undanganApkBerbahaya() {
        val v = ApkAnalyzer.analyze("UndanganNikah.apk")
        assertEquals(Level.BAHAYA, v.level)
        assertEquals(2, v.reasons.size)
    }

    @Test fun hadiahBankApkBerbahaya() {
        assertEquals(3, ApkAnalyzer.analyze("HadiahBNI.apk").reasons.size)
    }

    @Test fun whatsappWaspada() {
        assertEquals(Level.WASPADA, ApkAnalyzer.analyze("WhatsApp").level)
    }

    @Test fun namaBiasaAman() {
        assertEquals(Level.AMAN, ApkAnalyzer.analyze("Kalkulator").level)
    }
}
