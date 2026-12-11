package com.example

import com.example.data.academy.CyberAcademyEngine
import com.example.data.academy.CyberCodingEngine
import com.example.data.apex.ApexRedTeamEngine
import com.example.data.crypto.CryptoSecurityLab
import com.example.data.server.ItServerThreatEngine
import com.example.domain.model.ApexCommand
import com.example.domain.model.CvssMetricsInput
import com.example.domain.model.EducationLevel
import com.example.domain.model.VirtualServerDefenseState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CyberEnginesUnitTest {

    @Test
    fun `password audit evaluates strong generated token and rot13 decodes CTF`() {
        val lab = CryptoSecurityLab()
        val token = lab.generateSecureToken(24)
        val result = lab.auditPassword(token)
        assertEquals(24, result.length)
        assertTrue(result.entropyBits > 80.0)
        assertEquals("QWER{ROT13_HACKER_ETIS}", lab.rot13("DJRE{EBG13_UNPXRE_RGVF}"))
        assertEquals(64, lab.computeHashes("qwer", "secret").sha256.length)
        assertEquals(128, lab.computeHashes("qwer", "secret").sha512.length)
    }

    @Test
    fun `phishing analyzer and academy modules work across all levels`() {
        val engine = CyberAcademyEngine()
        val risky = engine.analyzePhishingUrl("http://login-dana-gratis.xyz/verify?kuota=1")
        assertTrue(risky.riskScore >= 55)
        assertFalse(risky.isSafeLikely)

        val safe = engine.analyzePhishingUrl("https://qwer.dev")
        assertTrue(safe.riskScore < 22)
        assertTrue(safe.isSafeLikely)

        assertEquals(5, engine.getCtfMissions().size)
        assertEquals("CADET TRAINEE", engine.rankForXp(0))
        assertEquals("CYBER SENTINEL", engine.rankForXp(500))

        EducationLevel.entries.forEach { level ->
            val mod = engine.getEducationModule(level)
            assertEquals(level, mod.level)
            assertTrue(mod.points.size >= 3)
            assertTrue(engine.analyzePhishingUrl(mod.samplePhishingUrl).riskScore >= 22)
        }
    }

    @Test
    fun `coding engine covers all 11 lessons and grades every starter vs demo accurately`() {
        val coding = CyberCodingEngine()
        val lessons = coding.getLessons()
        assertEquals(11, lessons.size)
        EducationLevel.entries.forEach { level ->
            assertTrue(lessons.any { it.level == level })
        }
        lessons.forEach { lesson ->
            assertFalse("Starter should fail for ${lesson.id}", coding.evaluateCode(lesson, lesson.starterCode).passed)
            assertTrue("Demo should pass for ${lesson.id}", coding.evaluateCode(lesson, lesson.viralDemoCode).passed)
        }
        val sd2 = lessons.first { it.id == "CODE_SD_2" }
        assertTrue(coding.evaluateCode(sd2, sd2.viralDemoCode).consoleLines.any { it.contains("QWER{ROT13_HACKER_ETIS}") })
    }

    @Test
    fun `it server threat engine provides global threat map edu modules and 4 step linux hardening`() {
        val srv = ItServerThreatEngine()
        assertTrue(srv.globalCities.size >= 8)
        assertTrue(srv.getAllThreatArcs().size >= 6)
        EducationLevel.entries.forEach { level ->
            val mod = srv.getServerEduModule(level)
            assertEquals(level, mod.level)
            assertTrue(mod.points.size >= 3)
        }

        var state = VirtualServerDefenseState()
        assertFalse(state.hardeningCompleted)
        state = srv.executeTerminalCommand("ufw deny 23/tcp", state)
        state = srv.executeTerminalCommand("ufw enable", state)
        state = srv.executeTerminalCommand("chmod 600 .env", state)
        assertFalse(state.hardeningCompleted)
        state = srv.executeTerminalCommand("server_tokens off", state)
        assertTrue(state.ufwActive && state.telnetBlocked && state.envProtected && state.nginxHidden)
        assertTrue(state.hardeningCompleted)
    }

    @Test
    fun `hacker reels provide 6 ethical episodes linked to valid coding lessons`() {
        val academy = CyberAcademyEngine()
        val coding = CyberCodingEngine()
        val lessonIds = coding.getLessons().map { it.id }.toSet()
        val reels = academy.getHackerReels()
        assertEquals(6, reels.size)
        reels.forEach { reel ->
            assertTrue("Script missing for ${reel.id}", reel.terminalScript.isNotBlank())
            assertTrue("Defense rule missing for ${reel.id}", reel.defenseRule.isNotBlank())
            assertTrue("Practice lesson missing for ${reel.id}: ${reel.practiceLessonId}", reel.practiceLessonId in lessonIds)
        }
    }

    @Test
    fun `apex red team engine computes cvss 3_1 detects ai llm flaws and escalates chains`() {
        val apex = ApexRedTeamEngine()
        val cvssCrit = apex.calculateCvss31(
            CvssMetricsInput(av = "N", ac = "L", pr = "N", ui = "N", scope = "U", conf = "H", integ = "H", avail = "H")
        )
        assertEquals(9.8, cvssCrit.score, 0.01)
        assertEquals("CRITICAL", cvssCrit.severityLabel)

        val aiPreset = apex.presets.first { it.command == ApexCommand.AI_REDTEAM }
        val aiReport = apex.analyze(ApexCommand.AI_REDTEAM, aiPreset.scope, aiPreset.stack, aiPreset.payload)
        assertTrue(aiReport.findings.any { it.id == "APEX-LLM-01" })
        assertTrue(aiReport.findings.any { it.id == "APEX-LLM-06" })
        assertTrue(aiReport.chains.isNotEmpty())
        assertTrue(aiReport.triageMarkdown.contains("[TRIAGE REPORT]"))
        assertTrue(aiReport.triageMarkdown.contains("CVSS"))
    }
}
