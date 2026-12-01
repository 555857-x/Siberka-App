package id.ac.ugm.siberka

import id.ac.ugm.siberka.domain.AiResponder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AiResponderTest {
    @Test fun otpGetsOtpAdvice() {
        assertTrue(AiResponder.reply("Ada yang minta kode OTP saya").contains("OTP"))
    }

    @Test fun transferGetsBankAdvice() {
        assertTrue(AiResponder.reply("saldo saya hilang").contains("bank"))
    }

    @Test fun sayaDoesNotTriggerVolunteer() {
        assertEquals(AiResponder.FALLBACK, AiResponder.reply("saya bingung"))
    }

    @Test fun yesConnectsVolunteer() {
        assertTrue(AiResponder.reply("Iya tolong").contains("sukarelawan"))
    }
}
