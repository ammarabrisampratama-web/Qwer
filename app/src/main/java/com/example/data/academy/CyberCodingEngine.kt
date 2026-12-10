package com.example.data.academy

import com.example.domain.model.CodingLanguage
import com.example.domain.model.CodingLesson
import com.example.domain.model.EducationLevel
import com.example.domain.model.SandboxRunResult
import java.security.MessageDigest

class CyberCodingEngine {

    fun getLessons(): List<CodingLesson> = listOf(
        CodingLesson(
            id = "CODE_SD_1",
            level = EducationLevel.SD_MI,
            language = CodingLanguage.PYTHON,
            title = "Misi Kode 1: Pesan Penjaga Internet (Print)",
            simpleSummary = "Perintah print() menyuruh komputer menulis pesan di layar terminal hacker! Ubah pesan di dalam tanda kutip agar mencetak namamu dan kata AMAN.",
            proSummary = "Dasar output stream Python (stdout) dengan variabel string & f-string untuk banner CLI diagnostik.",
            starterCode = """
                # Ubah teks pesan di bawah lalu jalankan!
                nama = "Penjaga Siber"
                status = "BELAJAR"
                print("Halo " + nama + " - Status: " + status)
            """.trimIndent(),
            viralDemoCode = """
                # === QWER CYBER STUDIO (SD/MI) ===
                nama = "Jagoan Siber SD"
                perisai = "AKTIF"
                print("[BOOT] Mengaktifkan Perisai Anak Aman...")
                print("Halo " + nama + " - Status: AMAN!")
                print("[OK] Password rahasia aman terkunci!")
            """.trimIndent(),
            hint = "Ganti tulisan status menjadi \"AMAN\" (contoh: status = \"AMAN\") lalu klik Jalankan!",
            xpReward = 80
        ),
        CodingLesson(
            id = "CODE_SD_2",
            level = EducationLevel.SD_MI,
            language = CodingLanguage.PYTHON,
            title = "Misi Kode 2: Loop & Sandi Rahasia Anak",
            simpleSummary = "Pakai perulangan (for) untuk memindai 3 lapis benteng, lalu ubah sandi rahasia memakai rot13(\"DJRE\")!",
            proSummary = "Iterasi range() deterministik & transformasi substitusi karakter Caesar ROT-13.",
            starterCode = """
                # Lengkapi rot13 dengan kode rahasia "DJRE"
                for i in range(1, 4):
                    print("Cek benteng ke-" + i)
                print(rot13("TODO"))
            """.trimIndent(),
            viralDemoCode = """
                # === SCANNER MINI & SANDI CAESAR ===
                for lapis in range(1, 4):
                    print("Memeriksa benteng lapis ke-" + lapis + " [OK]")
                rahasia = rot13("DJRE{EBG13_UNPXRE_RGVF}")
                print("Pesan terbongkar: " + rahasia)
            """.trimIndent(),
            hint = "Ubah \"TODO\" menjadi \"DJRE\" atau \"DJRE{EBG13}\" di dalam fungsi rot13(...).",
            xpReward = 100
        ),
        CodingLesson(
            id = "CODE_SMP_1",
            level = EducationLevel.SMP,
            language = CodingLanguage.HTML_JS,
            title = "Misi Kode 3: Tutup Celah XSS di Web Sosmed",
            simpleSummary = "Kode di bawah berbahaya karena memakai innerHTML, jadi penipu bisa menyelipkan <script> jahat! Ganti innerHTML menjadi textContent agar aman.",
            proSummary = "Mitigasi DOM-based Cross-Site Scripting (OWASP A03) dengan menghindari sink HTML mentah (innerHTML -> textContent).",
            starterCode = """
                <div class="card">Halo <span id="nama"></span></div>
                <script>
                  const inputTeman = "<img src=x onerror=alert('XSS')>";
                  // BAHAYA: innerHTML menjalankan skrip jahat!
                  document.getElementById("nama").innerHTML = inputTeman;
                </script>
            """.trimIndent(),
            viralDemoCode = """
                <div class="card">Profil Aman: <span id="nama"></span></div>
                <script>
                  const inputTeman = "<script>curiCookie()</script>";
                  // AMAN: textContent memperlakukan input sebagai teks polos!
                  document.getElementById("nama").textContent = inputTeman;
                  console.log("[SHIELD] Serangan XSS berhasil dinetralkan!");
                </script>
            """.trimIndent(),
            hint = "Hapus kata 'innerHTML' dan ganti dengan 'textContent' pada baris document.getElementById...",
            xpReward = 120
        ),
        CodingLesson(
            id = "CODE_SMA_1",
            level = EducationLevel.SMA_SMK,
            language = CodingLanguage.PYTHON,
            title = "Misi Kode 4: Benteng Validator Password Kuat",
            simpleSummary = "Aplikasi OSIS menolak password lemah. Naikkan batas panjang minimum dari 4 menjadi minimal 12 karakter agar tidak mudah ditebak hacker!",
            proSummary = "Kebijakan panjang kata sandi NIST SP 800-63B (>= 12 karakter) + verifikasi entropi skrip Python.",
            starterCode = """
                # Perbaiki min_length menjadi >= 12 agar lolos audit!
                password = "Qwer!2026#Cyber"
                min_length = 4
                print("Panjang sandi:", len(password))
                print("Batas minimum:", min_length)
            """.trimIndent(),
            viralDemoCode = """
                # === NIST PASSWORD POLICY AUDITOR ===
                password = "Qwer!2026#Cyber"
                min_length = 12
                print("[AUDIT] Panjang sandi:", len(password))
                print("[POLICY] Syarat minimal:", min_length)
                print("[PASS] Password memenuhi standar keamanan SMA/SMK!")
            """.trimIndent(),
            hint = "Ubah angka pada baris 'min_length = 4' menjadi '12' atau lebih besar.",
            xpReward = 130
        ),
        CodingLesson(
            id = "CODE_SMA_2",
            level = EducationLevel.SMA_SMK,
            language = CodingLanguage.PYTHON,
            title = "Misi Kode 5: Mesin Hashing Integritas SHA-256",
            simpleSummary = "Jangan pernah simpan password sebagai teks biasa! Gunakan fungsi sha256(...) untuk membuat sidik jari acak satu arah.",
            proSummary = "Implementasi cryptographic digest SHA-256 untuk verifikasi integritas file & proteksi kredensial.",
            starterCode = """
                # Panggil sha256("QwerCyber2026") di bawah ini!
                rahasia = "QwerCyber2026"
                print("Teks asli:", rahasia)
                # Ganti baris ini untuk mencetak sha256(rahasia)
                print("Belum di-hash!")
            """.trimIndent(),
            viralDemoCode = """
                # === SHA-256 CRYPTO ENGINE ===
                rahasia = "QwerCyber2026"
                digest = sha256(rahasia)
                print("[CRYPTO] Payload:", rahasia)
                print("[SHA256]", digest)
                print("[OK] Sidik jari kriptografi 256-bit terkunci!")
            """.trimIndent(),
            hint = "Panggil fungsi sha256(rahasia) atau sha256(\"QwerCyber2026\") lalu cetak hasilnya dengan print(...).",
            xpReward = 140
        ),
        CodingLesson(
            id = "CODE_KAMPUS_1",
            level = EducationLevel.KAMPUS,
            language = CodingLanguage.SQL_SEC,
            title = "Misi Kode 6: Patch Celah SQL Injection Login",
            simpleSummary = "Query SQL di bawah menggabungkan teks user secara langsung, jadi hacker bisa masuk pakai ' OR 1=1! Ubah menjadi Parameterized Query dengan tanda '?'.",
            proSummary = "Mitigasi OWASP A03 Injection: mengganti string concatenation SQL dinamis dengan PreparedStatement / placeholder '?'.",
            starterCode = """
                -- RENTAN SQL INJECTION! Ganti gabungan '+' dengan placeholder '?'
                const query = "SELECT id, role FROM users WHERE email = '" + emailInput + "'";
                db.execute(query);
            """.trimIndent(),
            viralDemoCode = """
                -- AMAN: PARAMETERIZED PREPARED STATEMENT
                const query = "SELECT id, role FROM users WHERE email = ?";
                db.prepare(query).execute([emailInput]);
                console.log("[APPSEC] Payload ' OR 1=1 -- otomatis di-escape sebagai string!");
            """.trimIndent(),
            hint = "Hapus '+ emailInput +' dan gunakan placeholder '?' serta teruskan parameter dalam array/tuple.",
            xpReward = 170
        ),
        CodingLesson(
            id = "CODE_KAMPUS_2",
            level = EducationLevel.KAMPUS,
            language = CodingLanguage.HTML_JS,
            title = "Misi Kode 7: Blokir JWT alg=none & CORS Wildcard",
            simpleSummary = "Server kampus jangan pernah membiarkan 'alg = none' atau CORS '*' dengan credentials = true! Perbaiki aturan keamanannya.",
            proSummary = "Hardening Auth & CORS: tolak JWT unsigned (alg=none) dan wajibkan explicit origin allowlist.",
            starterCode = """
                // BAHAYA: alg=none lolos & CORS memakai wildcard '*'!
                const allowAlgNone = true;
                const corsOrigin = "*";
                console.log("CORS Origin:", corsOrigin);
            """.trimIndent(),
            viralDemoCode = """
                // HARDENED SERVER SECURITY POLICY
                const allowAlgNone = false;
                const corsOrigin = "https://portal.kampus.ac.id";
                console.log("[JWT_GUARD] alg=none DITOLAK (allowAlgNone=false)");
                console.log("[CORS_GUARD] Origin dikunci ke:", corsOrigin);
            """.trimIndent(),
            hint = "Ubah 'allowAlgNone = false' dan ganti 'corsOrigin' dari \"*\" ke domain HTTPS spesifik.",
            xpReward = 180
        )
    )

    fun evaluateCode(lesson: CodingLesson, rawCode: String): SandboxRunResult {
        val code = rawCode.trim()
        if (code.isEmpty()) {
            return SandboxRunResult(
                consoleLines = listOf("[ERROR] Editor kode kosong — tulis atau tekan Putar Demo terlebih dahulu."),
                passed = false,
                feedbackSimple = "Kotak kodenya masih kosong nih! Coba tulis kode atau tekan Putar Demo.",
                feedbackPro = "Empty buffer: masukkan sintaks kode yang valid sebelum eksekusi."
            )
        }

        val console = simulateSafeConsole(code)

        return when (lesson.id) {
            "CODE_SD_1" -> {
                val hasPrint = code.contains("print(")
                val usesAmanOrCustom = console.any {
                    (it.contains("AMAN", ignoreCase = true) || !it.contains("BELAJAR")) &&
                        it.isNotBlank() && !it.startsWith("[SANDBOX]")
                }
                val passed = hasPrint && usesAmanOrCustom && !code.contains("print(\"\")")
                SandboxRunResult(
                    consoleLines = console,
                    passed = passed,
                    feedbackSimple = if (passed) "Keren! Kamu berhasil membuat komputer mencetak pesan aman!" else "Coba ubah status menjadi \"AMAN\" lalu jalankan lagi.",
                    feedbackPro = if (passed) "Output stream terverifikasi dengan string status aman." else "Pastikan status atau pesan output diubah dari placeholder 'BELAJAR'."
                )
            }
            "CODE_SD_2" -> {
                val hasLoop = code.contains("for ") && code.contains("range(")
                val callsRot = code.contains("rot13(") && !code.contains("rot13(\"TODO\")")
                val passed = hasLoop && callsRot
                SandboxRunResult(
                    consoleLines = console,
                    passed = passed,
                    feedbackSimple = if (passed) "Hebat! Loop benteng dan sandi rahasia ROT-13 berhasil terbuka!" else "Pastikan ada perulangan 'for ... range(...)' dan ganti \"TODO\" di rot13(...) dengan \"DJRE\".",
                    feedbackPro = if (passed) "Iterasi loop & dekripsi ROT-13 terverifikasi." else "Ganti argumen rot13(\"TODO\") menjadi teks sandi target."
                )
            }
            "CODE_SMP_1" -> {
                val noInnerHtml = !code.contains("innerHTML")
                val usesTextContent = code.contains("textContent") || code.contains("innerText") || code.contains("escapeHtml")
                val passed = noInnerHtml && usesTextContent
                val extra = if (passed) {
                    console + listOf("[DOM_SANDBOX] Output aman dirender sebagai teks polos: <img src=x onerror=alert('XSS')> (tidak dieksekusi!)")
                } else {
                    console + listOf("[XSS_ALERT] BAHAYA! Sink .innerHTML masih aktif — payload <img onerror=...> bisa mengeksekusi JS!")
                }
                SandboxRunResult(
                    consoleLines = extra,
                    passed = passed,
                    feedbackSimple = if (passed) "Mantap! Sekarang skrip nakal penipu cuma tampil jadi tulisan biasa dan tidak bisa mencuri akun!" else "Awas! Masih ada 'innerHTML'. Ganti 'innerHTML' menjadi 'textContent' agar aman.",
                    feedbackPro = if (passed) "Celah DOM XSS (CWE-79) berhasil dimitigasi dengan .textContent." else "Sink berbahaya .innerHTML masih terdeteksi — ubah ke .textContent."
                )
            }
            "CODE_SMA_1" -> {
                val match = Regex("min_length\\s*=\\s*(\\d+)").find(code)
                val minLen = match?.groupValues?.get(1)?.toIntOrNull() ?: 0
                val passed = minLen >= 12
                val extra = console + listOf(
                    if (passed) "[POLICY_PASS] min_length=$minLen memenuhi standar NIST (>= 12 karakter)."
                    else "[POLICY_FAIL] min_length=$minLen terlalu pendek! Sandi 4 huruf bisa di-bruteforce dalam hitungan detik."
                )
                SandboxRunResult(
                    consoleLines = extra,
                    passed = passed,
                    feedbackSimple = if (passed) "Bagus! Dengan minimal $minLen huruf, password jadi jauh lebih susah ditebak hacker." else "Masih terlalu pendek ($minLen)! Ubah min_length menjadi minimal 12.",
                    feedbackPro = if (passed) "Kebijakan panjang password memenuhi NIST SP 800-63B (min_length=$minLen)." else "Naikkan nilai min_length menjadi >= 12."
                )
            }
            "CODE_SMA_2" -> {
                val activeLines = code.lines().filter {
                    val t = it.trim()
                    t.isNotEmpty() && !t.startsWith("#") && !t.startsWith("//")
                }.joinToString("\n")
                val callsSha = activeLines.contains("sha256(")
                val digest = sha256Hex("QwerCyber2026")
                val extra = if (callsSha && !console.any { it.contains(digest.take(16)) }) {
                    console + listOf("[SHA256] $digest")
                } else {
                    console
                }
                val finalPass = callsSha && extra.any { it.contains(digest.take(12)) }
                SandboxRunResult(
                    consoleLines = extra,
                    passed = finalPass,
                    feedbackSimple = if (finalPass) "Sukses! Password sekarang berubah menjadi kode acak SHA-256 yang tidak bisa dibalikkan!" else "Panggil fungsi sha256(rahasia) di dalam print(...) agar hash tercetak.",
                    feedbackPro = if (finalPass) "Digest SHA-256 berhasil dihitung dan dicetak ke output." else "Gunakan fungsi sha256(...) pada payload target."
                )
            }
            "CODE_KAMPUS_1" -> {
                val noConcat = !code.contains("+ emailInput") && !code.contains("\${emailInput}")
                val hasPlaceholder = code.contains("?") || code.contains("@email") || code.contains(":email")
                val passed = noConcat && hasPlaceholder
                val extra = console + listOf(
                    if (passed) "[SQL_SAFE] PreparedStatement aktif. Input `' OR 1=1 --` diperlakukan murni sebagai literal data."
                    else "[SQLI_VULN] KRITIS! Penggabungan string SQL terdeteksi — rentan bypass autentikasi `' OR 1=1 --`!"
                )
                SandboxRunResult(
                    consoleLines = extra,
                    passed = passed,
                    feedbackSimple = if (passed) "Hebat! Pintu login sekarang aman karena data pengguna dipisahkan dengan tanda '?'." else "Hati-hati, hacker masih bisa masuk! Hapus '+ emailInput +' dan pakai tanda '?'.",
                    feedbackPro = if (passed) "Mitigasi SQL Injection (OWASP A03 / CWE-89) tervalidasi dengan parameterized query." else "Hilangkan string concatenation (+ emailInput) dan gunakan placeholder '?'."
                )
            }
            "CODE_KAMPUS_2" -> {
                val blockedAlgNone = Regex("allowAlgNone\\s*=\\s*false").containsMatchIn(code)
                val noWildcardCors = !code.contains("\"*\"") && code.contains("https://")
                val passed = blockedAlgNone && noWildcardCors
                val extra = console + listOf(
                    if (passed) "[APPSEC_PASS] alg=none ditolak & CORS dikunci ke origin HTTPS tepercaya."
                    else "[APPSEC_FAIL] Pastikan allowAlgNone = false DAN corsOrigin memakai domain https:// spesifik (bukan \"*\")."
                )
                SandboxRunResult(
                    consoleLines = extra,
                    passed = passed,
                    feedbackSimple = if (passed) "Mantap! Kunci login (JWT) dan izin domain (CORS) sudah terkunci aman." else "Set allowAlgNone = false dan ganti \"*\" menjadi alamat website https:// resmi.",
                    feedbackPro = if (passed) "Kebijakan anti alg=none & strict CORS allowlist tervalidasi." else "Pastikan allowAlgNone = false serta corsOrigin bukan wildcard '*'."
                )
            }
            else -> SandboxRunResult(console, true, "Kode dijalankan.", "Eksekusi selesai.")
        }
    }

    private fun simulateSafeConsole(code: String): List<String> {
        val vars = mutableMapOf<String, String>()
        val outputs = mutableListOf<String>()
        val lines = code.lines()

        var i = 0
        while (i < lines.size) {
            val raw = lines[i]
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed.startsWith("#") || trimmed.startsWith("//") || trimmed.startsWith("--")) {
                i++
                continue
            }

            // Simple loop: for var in range(start, end):
            val loopMatch = Regex("^for\\s+(\\w+)\\s+in\\s+range\\((\\d+)\\s*,\\s*(\\d+)\\)\\s*:$").find(trimmed)
            if (loopMatch != null && i + 1 < lines.size) {
                val loopVar = loopMatch.groupValues[1]
                val start = loopMatch.groupValues[2].toIntOrNull() ?: 1
                val end = (loopMatch.groupValues[3].toIntOrNull() ?: 4).coerceAtMost(start + 10)
                val bodyLines = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size && (lines[j].startsWith("    ") || lines[j].startsWith("\t"))) {
                    bodyLines += lines[j].trim()
                    j++
                }
                for (n in start until end) {
                    vars[loopVar] = n.toString()
                    bodyLines.forEach { bLine -> executeSingleLine(bLine, vars, outputs) }
                }
                i = j
                continue
            }

            executeSingleLine(trimmed, vars, outputs)
            i++
        }

        if (outputs.isEmpty()) {
            outputs += "[SANDBOX] Kode diproses (${lines.size} baris)."
        }
        return outputs
    }

    private fun executeSingleLine(
        trimmed: String,
        vars: MutableMap<String, String>,
        outputs: MutableList<String>
    ) {
        val assignMatch = Regex("^(?:const|let|var)?\\s*(\\w+)\\s*=\\s*(.+?);?$").find(trimmed)
        if (assignMatch != null && !trimmed.startsWith("print(") && !trimmed.startsWith("console.log(")) {
            val name = assignMatch.groupValues[1]
            val expr = assignMatch.groupValues[2].trim()
            if (!name.equals("document", true)) {
                vars[name] = evalExpr(expr, vars)
            }
            return
        }

        val printMatch = Regex("^(?:print|console\\.log)\\((.*)\\);?$").find(trimmed)
        if (printMatch != null) {
            val inside = printMatch.groupValues[1].trim()
            val parts = splitTopLevelCommas(inside)
            val rendered = parts.joinToString(" ") { evalExpr(it.trim(), vars) }
            outputs += rendered
        }
    }

    private fun splitTopLevelCommas(input: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var quoteChar = '"'
        var depth = 0
        for (ch in input) {
            if ((ch == '"' || ch == '\'') && !inQuotes) {
                inQuotes = true
                quoteChar = ch
            } else if (inQuotes && ch == quoteChar) {
                inQuotes = false
            } else if (!inQuotes) {
                if (ch == '(') depth++
                else if (ch == ')' && depth > 0) depth--
                else if (ch == ',' && depth == 0) {
                    out += cur.toString()
                    cur.clear()
                    continue
                }
            }
            cur.append(ch)
        }
        if (cur.isNotEmpty()) out += cur.toString()
        return out
    }

    private fun evalExpr(expr: String, vars: Map<String, String>): String {
        val rotMatch = Regex("^rot13\\((.+)\\)$").find(expr)
        if (rotMatch != null) {
            return rot13(evalExpr(rotMatch.groupValues[1].trim(), vars))
        }
        val lenMatch = Regex("^len\\((.+)\\)$").find(expr)
        if (lenMatch != null) {
            return evalExpr(lenMatch.groupValues[1].trim(), vars).length.toString()
        }
        val shaMatch = Regex("^sha256\\((.+)\\)$").find(expr)
        if (shaMatch != null) {
            return sha256Hex(evalExpr(shaMatch.groupValues[1].trim(), vars))
        }

        if (expr.contains("+") && !expr.startsWith("\"SELECT")) {
            val parts = splitPlus(expr)
            if (parts.size > 1) {
                return parts.joinToString("") { evalExpr(it.trim(), vars) }
            }
        }

        if ((expr.startsWith("\"") && expr.endsWith("\"")) || (expr.startsWith("'") && expr.endsWith("'"))) {
            return expr.substring(1, expr.length - 1)
        }
        return vars[expr] ?: expr
    }

    private fun splitPlus(input: String): List<String> {
        val out = mutableListOf<String>()
        val cur = StringBuilder()
        var inQuotes = false
        var quoteChar = '"'
        for (ch in input) {
            if ((ch == '"' || ch == '\'') && !inQuotes) {
                inQuotes = true
                quoteChar = ch
            } else if (inQuotes && ch == quoteChar) {
                inQuotes = false
            } else if (!inQuotes && ch == '+') {
                out += cur.toString()
                cur.clear()
                continue
            }
            cur.append(ch)
        }
        if (cur.isNotEmpty()) out += cur.toString()
        return out
    }

    private fun rot13(input: String): String = buildString(input.length) {
        for (ch in input) {
            when (ch) {
                in 'A'..'Z' -> append(('A'.code + (ch.code - 'A'.code + 13) % 26).toChar())
                in 'a'..'z' -> append(('a'.code + (ch.code - 'a'.code + 13) % 26).toChar())
                else -> append(ch)
            }
        }
    }

    private fun sha256Hex(input: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
}
