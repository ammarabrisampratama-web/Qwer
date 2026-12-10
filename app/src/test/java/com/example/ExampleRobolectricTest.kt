package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.crypto.CryptoSecurityLab
import com.example.domain.model.Severity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Qwer", appName)
    }

    @Test
    fun `jwt auditor detects alg none critical vulnerability`() {
        val lab = CryptoSecurityLab()
        // {"alg":"none","typ":"JWT"}.{"sub":"admin"}.
        val token = "eyJhbGciOiJub25lIiwidHlwIjoiSldUIn0.eyJzdWIiOiJhZG1pbiJ9."
        val audit = lab.auditJwt(token)
        assertTrue(audit.validStructure)
        assertEquals("none", audit.algorithm)
        assertTrue(audit.findings.any { it.severity == Severity.CRITICAL })
    }

    @Test
    fun `crypto lab computes deterministic sha256 and hmac`() {
        val lab = CryptoSecurityLab()
        val hashes = lab.computeHashes("qwer", "secret")
        assertEquals(64, hashes.sha256.length)
        assertEquals(128, hashes.sha512.length)
        assertEquals(64, hashes.hmacSha256?.length)
        assertEquals("qwer", lab.decodeBase64(lab.encodeBase64("qwer")))
        assertEquals("qwer", lab.decodeHex(lab.encodeHex("qwer")))
    }

    @Test
    fun `password audit evaluates strong generated token`() {
        val lab = CryptoSecurityLab()
        val token = lab.generateSecureToken(24)
        val result = lab.auditPassword(token)
        assertEquals(24, result.length)
        assertTrue(result.entropyBits > 80.0)
    }

    @Test
    fun `rot13 cipher decodes CTF flag accurately`() {
        val lab = CryptoSecurityLab()
        val encoded = "DJRE{EBG13_UNPXRE_RGVF}"
        assertEquals("QWER{ROT13_HACKER_ETIS}", lab.rot13(encoded))
    }

    @Test
    fun `phishing analyzer flags suspicious lookalike and safe domain`() {
        val engine = com.example.data.academy.CyberAcademyEngine()
        val risky = engine.analyzePhishingUrl("http://login-dana-gratis.xyz/verify?kuota=1")
        assertTrue(risky.riskScore >= 55)
        assertTrue(!risky.isSafeLikely)

        val safe = engine.analyzePhishingUrl("https://qwer.dev")
        assertTrue(safe.riskScore < 22)
        assertTrue(safe.isSafeLikely)
    }

    @Test
    fun `ctf missions list is populated with valid rank progression`() {
        val engine = com.example.data.academy.CyberAcademyEngine()
        val missions = engine.getCtfMissions()
        assertEquals(5, missions.size)
        assertEquals("CADET TRAINEE", engine.rankForXp(0))
        assertEquals("CYBER SENTINEL", engine.rankForXp(500))
    }

    @Test
    fun `education modules cover SD_MI through Kampus with sample URLs`() {
        val engine = com.example.data.academy.CyberAcademyEngine()
        com.example.domain.model.EducationLevel.entries.forEach { level ->
            val mod = engine.getEducationModule(level)
            assertEquals(level, mod.level)
            assertTrue(mod.points.size >= 3)
            val analysis = engine.analyzePhishingUrl(mod.samplePhishingUrl)
            assertTrue(analysis.riskScore >= 22)
        }
    }

    @Test
    fun `coding engine covers all education levels and grades SD loop plus ROT13`() {
        val coding = com.example.data.academy.CyberCodingEngine()
        val lessons = coding.getLessons()
        assertEquals(11, lessons.size)
        com.example.domain.model.EducationLevel.entries.forEach { level ->
            assertTrue(lessons.any { it.level == level })
        }
        lessons.forEach { lesson ->
            assertTrue("Starter should fail for ${lesson.id}", !coding.evaluateCode(lesson, lesson.starterCode).passed)
            assertTrue("Demo should pass for ${lesson.id}", coding.evaluateCode(lesson, lesson.viralDemoCode).passed)
        }

        val sd2 = lessons.first { it.id == "CODE_SD_2" }
        val failRes = coding.evaluateCode(sd2, sd2.starterCode)
        assertTrue(!failRes.passed)

        val passRes = coding.evaluateCode(sd2, sd2.viralDemoCode)
        assertTrue(passRes.passed)
        assertTrue(passRes.consoleLines.any { it.contains("QWER{ROT13_HACKER_ETIS}") })
    }

    @Test
    fun `coding engine detects XSS innerHTML vulnerability and approves textContent fix`() {
        val coding = com.example.data.academy.CyberCodingEngine()
        val xssLesson = coding.getLessons().first { it.id == "CODE_SMP_1" }
        assertTrue(!coding.evaluateCode(xssLesson, xssLesson.starterCode).passed)
        assertTrue(coding.evaluateCode(xssLesson, xssLesson.viralDemoCode).passed)
    }

    @Test
    fun `coding engine rejects SQL concatenation and approves parameterized query`() {
        val coding = com.example.data.academy.CyberCodingEngine()
        val sqliLesson = coding.getLessons().first { it.id == "CODE_KAMPUS_1" }
        assertTrue(!coding.evaluateCode(sqliLesson, sqliLesson.starterCode).passed)
        assertTrue(coding.evaluateCode(sqliLesson, sqliLesson.viralDemoCode).passed)
    }

    @Test
    fun `it server threat engine provides global map arcs edu modules and linux hardening`() {
        val srv = com.example.data.server.ItServerThreatEngine()
        assertTrue(srv.globalCities.size >= 8)
        val arcs = srv.getAllThreatArcs()
        assertTrue(arcs.size >= 6)
        com.example.domain.model.EducationLevel.entries.forEach { level ->
            val mod = srv.getServerEduModule(level)
            assertEquals(level, mod.level)
            assertTrue(mod.points.size >= 3)
        }

        var state = com.example.domain.model.VirtualServerDefenseState()
        assertTrue(!state.hardeningCompleted)
        state = srv.executeTerminalCommand("ufw deny 23/tcp", state)
        state = srv.executeTerminalCommand("ufw enable", state)
        state = srv.executeTerminalCommand("chmod 600 .env", state)
        assertTrue(!state.hardeningCompleted)
        state = srv.executeTerminalCommand("server_tokens off", state)
        assertTrue(state.ufwActive && state.telnetBlocked && state.envProtected && state.nginxHidden)
        assertTrue(state.hardeningCompleted)
    }
}
