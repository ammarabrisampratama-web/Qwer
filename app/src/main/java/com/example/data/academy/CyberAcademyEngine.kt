package com.example.data.academy

import com.example.domain.model.CtfMission
import com.example.domain.model.CyberTerm
import com.example.domain.model.EducationLevel
import com.example.domain.model.EducationModule
import com.example.domain.model.HackerReelEpisode
import com.example.domain.model.PhishingAnalysisResult
import com.example.domain.model.PhishingIndicator
import com.example.domain.model.ReelVisualMode
import com.example.domain.model.Severity
import java.net.URI
import java.util.Locale

class CyberAcademyEngine {

    private val suspiciousTlds = setOf("xyz", "tk", "top", "gq", "ml", "cf", "ga", "click", "loan", "buzz", "work")
    private val shorteners = setOf("bit.ly", "tinyurl.com", "t.co", "s.id", "rb.gy", "cutt.ly", "shorturl.at")
    private val lureKeywords = listOf("login", "verify", "verifikasi", "hadiah", "kuota", "gratis", "claim", "klaim", "suspend", "blokir", "update-akun", "secure-auth")
    private val targetedBrands = listOf(
        "google" to listOf("g00gle", "googie", "gooogle", "g0ogle"),
        "paypal" to listOf("paypa1", "paypai", "payp4l"),
        "instagram" to listOf("1nstagram", "lnstagram", "instagrarn"),
        "whatsapp" to listOf("whatsap-", "whatsapp-promo", "whatsaap"),
        "dana" to listOf("dana-kaget", "dana-gratis", "klaim-dana"),
        "bri" to listOf("bri-promo", "brimo-verifikasi", "ib-bri"),
        "bca" to listOf("bca-hadiah", "klikbca-verifikasi"),
        "roblox" to listOf("robux-gratis", "r0blox", "roblox-claim")
    )

    fun analyzePhishingUrl(rawInput: String): PhishingAnalysisResult {
        val trimmed = rawInput.trim()
        require(trimmed.isNotEmpty()) { "Masukkan tautan atau domain yang ingin diperiksa." }

        val normalized = if (trimmed.startsWith("http://", true) || trimmed.startsWith("https://", true)) {
            trimmed
        } else {
            "https://$trimmed"
        }

        val uri = runCatching { URI(normalized) }.getOrNull()
        val host = (uri?.host ?: trimmed.substringAfter("://").substringBefore("/").substringBefore(":"))
            .lowercase(Locale.US)
        val fullLower = normalized.lowercase(Locale.US)

        var risk = 0
        val indicators = mutableListOf<PhishingIndicator>()

        if (normalized.startsWith("http://", ignoreCase = true)) {
            risk += 24
            indicators += PhishingIndicator(
                title = "Koneksi Tidak Terenkripsi (HTTP)",
                severity = Severity.HIGH,
                detail = "Data yang diketik (sandi/OTP) bisa disadap di Wi-Fi publik."
            )
        } else {
            indicators += PhishingIndicator(
                title = "Transport HTTPS Aktif",
                severity = Severity.PASS,
                detail = "Trafik antara browser dan server terenkripsi TLS (tetap cek keaslian domain!)."
            )
        }

        if (trimmed.contains("@")) {
            risk += 35
            indicators += PhishingIndicator(
                title = "Trik Pengalihan Karakter '@'",
                severity = Severity.CRITICAL,
                detail = "Browser mengabaikan teks sebelum '@' dan mengarahkan Anda ke server berbeda!"
            )
        }

        val isIpLiteral = host.matches(Regex("^\\d{1,3}(\\.\\d{1,3}){3}$"))
        if (isIpLiteral) {
            risk += 35
            indicators += PhishingIndicator(
                title = "Menggunakan Alamat IP Mentah",
                severity = Severity.CRITICAL,
                detail = "Situs resmi sekolah, bank, atau layanan tepercaya hampir selalu memakai nama domain, bukan IP mentah."
            )
        }

        if (host.contains("xn--")) {
            risk += 35
            indicators += PhishingIndicator(
                title = "Indikasi Serangan Homograph (Punycode xn--)",
                severity = Severity.CRITICAL,
                detail = "Domain memakai karakter Unicode mirip huruf Latin untuk menipu mata pengguna."
            )
        }

        val tld = host.substringAfterLast(".", "")
        if (tld in suspiciousTlds) {
            risk += 22
            indicators += PhishingIndicator(
                title = "Ekstensi Domain Berisiko (.$tld)",
                severity = Severity.MEDIUM,
                detail = "TLD .$tld sering dipakai domain sekali pakai untuk kampanye phishing/scam."
            )
        }

        if (host in shorteners) {
            risk += 18
            indicators += PhishingIndicator(
                title = "Pemendek Tautan ($host)",
                severity = Severity.MEDIUM,
                detail = "Tujuan asli disembunyikan; pastikan Anda tahu siapa pengirim tautan ini."
            )
        }

        val dotCount = host.count { it == '.' }
        if (dotCount >= 3 && !isIpLiteral) {
            risk += 18
            indicators += PhishingIndicator(
                title = "Subdomain Berlapis Berlebihan ($dotCount titik)",
                severity = Severity.MEDIUM,
                detail = "Teknik klasik menempatkan nama merek di depan (cth: login.sekolah.asli.scam.xyz)."
            )
        }

        targetedBrands.forEach { (brand, typos) ->
            if (typos.any { fullLower.contains(it) }) {
                risk += 35
                indicators += PhishingIndicator(
                    title = "Typosquatting / Peniruan Merek ($brand)",
                    severity = Severity.CRITICAL,
                    detail = "Terdeteksi ejaan mirip '$brand' yang dimodifikasi (angka 0/1 atau tanda hubung palsu)."
                )
            }
        }

        val matchedLures = lureKeywords.filter { fullLower.contains(it) }
        if (matchedLures.isNotEmpty()) {
            risk += (matchedLures.size * 10).coerceAtMost(25)
            indicators += PhishingIndicator(
                title = "Kata Kunci Pancingan (${matchedLures.take(3).joinToString(", ")})",
                severity = Severity.HIGH,
                detail = "Sering memicu rasa panik atau iming-iming hadiah agar korban buru-buru login."
            )
        }

        val clamped = risk.coerceIn(0, 100)
        val (verdict, isSafe, advice) = when {
            clamped >= 55 -> Triple(
                "BERBAHAYA • INDIKASI PHISHING KUAT",
                false,
                "JANGAN klik login, jangan masukkan OTP/sandi, dan jangan unduh file APK dari tautan ini."
            )
            clamped >= 22 -> Triple(
                "WASPADA • PERIKSA KEASLIAN PENGIRIM",
                false,
                "Verifikasi langsung ke situs resmi dengan mengetik domain secara manual di browser."
            )
            else -> Triple(
                "TERLIHAT WAJAR • RISIKO RENDAH",
                true,
                "Tidak ada pola penipuan struktural mencolok. Tetap pastikan domain benar milik pihak resmi."
            )
        }

        return PhishingAnalysisResult(
            normalizedUrl = normalized,
            host = host,
            riskScore = clamped,
            verdict = verdict,
            isSafeLikely = isSafe,
            indicators = indicators,
            advice = advice
        )
    }

    fun getCtfMissions(): List<CtfMission> = listOf(
        CtfMission(
            id = "CTF_01",
            title = "Misi 1: Intersep Payload Base64",
            category = "Kriptografi Dasar",
            xpReward = 100,
            briefing = "Tim SOC mencegat pesan Base64 dari log jaringan latihan. Dekode payload ini (bisa pakai Lab Kripto > Codec > BASE64) untuk mengambil Flag!",
            artifact = "UVdFUntTTUFfQ1lCRVJfR1VBUkR9",
            hint = "Pilih mode BASE64 di tab Lab Kripto -> Codec lalu tekan Decode.",
            expectedAnswer = "QWER{SMA_CYBER_GUARD}"
        ),
        CtfMission(
            id = "CTF_02",
            title = "Misi 2: Sandi Geser Caesar (ROT-13)",
            category = "Classical Cipher",
            xpReward = 100,
            briefing = "Pesan rahasia klub IT sekolah dienkripsi dengan rotasi huruf 13 langkah (ROT-13). Pecahkan kodenya!",
            artifact = "DJRE{EBG13_UNPXRE_RGVF}",
            hint = "Di tab Lab Kripto -> Codec, pilih mode ROT13 dan klik Decode.",
            expectedAnswer = "QWER{ROT13_HACKER_ETIS}"
        ),
        CtfMission(
            id = "CTF_03",
            title = "Misi 3: Celah JWT 'alg = none'",
            category = "AppSec & Auth",
            xpReward = 120,
            briefing = "Jika penyerang mengubah header JWT menjadi {\"alg\":\"none\"} dan server menerimanya, apa nama algoritma berbahaya yang harus ditolak server?",
            artifact = "Header: {\"alg\": \"none\", \"typ\": \"JWT\"}",
            hint = "Jawab dengan kata 4 huruf nama algoritma tanpa tanda tangan tersebut.",
            expectedAnswer = "none"
        ),
        CtfMission(
            id = "CTF_04",
            title = "Misi 4: Dekode Paket Hexadecimal",
            category = "Forensik Jaringan",
            xpReward = 120,
            briefing = "Sniffer menangkap string Hex dari paket diagnostik lokal. Ubah Hex berikut menjadi teks ASCII yang terbaca!",
            artifact = "515745527b4845585f4445434f4445447d",
            hint = "Buka tab Lab Kripto -> Codec -> HEX -> Decode.",
            expectedAnswer = "QWER{HEX_DECODED}"
        ),
        CtfMission(
            id = "CTF_05",
            title = "Misi 5: Pertahanan Anti-Clickjacking",
            category = "OWASP Web Defense",
            xpReward = 150,
            briefing = "Agar halaman login sekolah tidak bisa disisipkan ke dalam <iframe> situs penipu (Clickjacking), header HTTP apa yang harus dipasang?",
            artifact = "Ancaman: Invisible <iframe> overlay di atas tombol Login",
            hint = "Nama header standar OWASP dimulai dengan X-Frame-...",
            expectedAnswer = "X-Frame-Options"
        )
    )

    fun getGlossaryTerms(): List<CyberTerm> = listOf(
        CyberTerm(
            term = "TLS / HTTPS (X.509)",
            simpleMeaning = "Gembok enkripsi antara HP/laptop kamu dan server web agar chat atau password tidak bisa diintip di Wi-Fi umum.",
            realWorldExample = "Jika sertifikat kedaluwarsa atau memakai HTTP biasa, penyerang satu jaringan Wi-Fi dapat membaca data formulir."
        ),
        CyberTerm(
            term = "OWASP Security Headers (HSTS, CSP, XFO)",
            simpleMeaning = "Sabuk pengaman ekstra dari server web yang memerintahkan browser agar menolak skrip XSS jahat dan iframe penipu.",
            realWorldExample = "CSP mencegah skrip curian cookie berjalan meski ada celah injeksi teks di kolom komentar."
        ),
        CyberTerm(
            term = "CORS (Cross-Origin Resource Sharing)",
            simpleMeaning = "Aturan izin pintu belakang browser agar website asing tidak sembarangan mencuri data API akun kamu.",
            realWorldExample = "Jika CORS diset memantulkan semua Origin + Credentials, situs luar bisa membaca profilmu diam-diam."
        ),
        CyberTerm(
            term = "SPF, DMARC & CAA (DNS Security)",
            simpleMeaning = "KTP resmi domain di buku telepon internet agar hacker tidak bisa mengirim email palsu mengatasnamakan domainmu.",
            realWorldExample = "Tanpa DMARC, penipu bisa memalsukan alamat pengirim email resmi sekolah atau organisasi."
        ),
        CyberTerm(
            term = "JWT & Hashing (SHA-256)",
            simpleMeaning = "Tiket masuk digital (JWT) dan sidik jari satu arah (SHA-256) untuk menjaga password tidak pernah disimpan dalam bentuk teks polos.",
            realWorldExample = "Token JWT dengan alg=none bisa dipalsukan oleh siapa saja menjadi admin jika server lalai."
        )
    )

    fun getHygieneChecklist(): List<Pair<String, String>> = listOf(
        "2fa" to "Aktifkan Autentikasi 2-Faktor (2FA / Passkey) di email utama, IG, dan akun sekolah.",
        "unique_pass" to "Gunakan kata sandi unik ≥12 karakter (cek kekuatannya di Lab Kripto > Entropi).",
        "url_check" to "Selalu cek ejaan domain sebelum login — waspadai tautan .xyz/.tk atau iming-iming hadiah.",
        "apk_safety" to "Jangan instal file .apk kiriman chat asing (undangan/kurir palsu) karena rawan spyware OTP.",
        "public_wifi" to "Hindari transaksi atau login penting di Wi-Fi publik terbuka tanpa HTTPS."
    )

    fun getEducationModule(level: EducationLevel): EducationModule = when (level) {
        EducationLevel.SD_MI -> EducationModule(
            level = level,
            headline = "Misi Jagoan Internet Aman (SD / MI)",
            points = listOf(
                "Jangan pernah kasih kode OTP, password, atau foto kartu pelajar ke siapa pun di chat.",
                "Waspada link hadiah Robux/Diamond/Pulsa gratis — itu trik penipuan untuk mencuri akun!",
                "Minta izin orang tua atau guru sebelum mengunduh aplikasi atau mengklik tautan dari orang asing."
            ),
            samplePhishingUrl = "http://robux-gratis-claim.xyz/login"
        )
        EducationLevel.SMP -> EducationModule(
            level = level,
            headline = "Perisai Akun Sosmed & Chat (SMP)",
            points = listOf(
                "Aktifkan Verifikasi 2 Langkah (2FA) di WhatsApp, Instagram, TikTok, dan email.",
                "Cek ejaan domain sebelum login (bedakan google.com vs g00gle-security.tk).",
                "Tolak file .apk berlabel undangan nikah, paket kurir, atau cheat game karena berisiko malware."
            ),
            samplePhishingUrl = "https://accounts.g00gle-security.tk/claim"
        )
        EducationLevel.SMA_SMK -> EducationModule(
            level = level,
            headline = "Pelatihan Ethical Hacker & Klub IT (SMA / SMK)",
            points = listOf(
                "Pelajari cara kerja enkripsi TLS HTTPS, Base64, Hex, dan ROT-13 lewat Lab Kripto & Misi CTF.",
                "Pahami header keamanan web (HSTS, CSP, X-Frame-Options) untuk melindungi web sekolah/OSIS.",
                "Terapkan etika Rules of Engagement: uji hanya sistem milik sendiri atau yang berizin resmi."
            ),
            samplePhishingUrl = "http://login-dana-gratis.xyz/verify?kuota=1"
        )
        EducationLevel.KAMPUS -> EducationModule(
            level = level,
            headline = "AppSec, OWASP ASVS & PTES Audit (Kuliah / Kampus & Pro)",
            points = listOf(
                "Audit CORS Origin reflection + Credentials, JWT alg=none, dan kebocoran banner server.",
                "Verifikasi postur DNS/Email organisasi kampus: SPF, DMARC (p=reject), CAA, dan DNSSEC RDAP.",
                "Dokumentasikan temuan dalam Ringkasan Eksekutif & Matriks 5-Dimensi di Brankas Audit."
            ),
            samplePhishingUrl = "https://portal-kampus-verify.top/sso/login"
        )
    }

    fun getHackerReels(): List<HackerReelEpisode> = listOf(
        HackerReelEpisode(
            id = "REEL_BRUTE",
            creatorHandle = "@qwer.sec",
            badgeTag = "EDUKASI HACKING • 01",
            title = "Kenapa Password \"123456\" Jebol dalam 0.01 Detik?",
            level = EducationLevel.SD_MI,
            visualMode = ReelVisualMode.PASSWORD_CRACK,
            captionSimple = "Mesin hacker menebak jutaan kata per detik! Pakai minimal 12 huruf + angka + simbol agar tidak bisa ditembus.",
            captionPro = "Simulasi brute-force offline GPU (~100B hash/s SHA-256) vs entropi NIST SP 800-63B >= 72 bit.",
            terminalScript = """
                $ qwer-crack --target demo_akun
                [TRY] "123456"        -> JEBOL! (0.01 detik)
                [TRY] "rahasia123"    -> JEBOL! (0.4 detik)
                [TRY] "Qwer!2026#Cy"  -> AMAN! (340 Miliar Tahun)
                [SHA256] Digest terkunci & 2FA aktif!
            """.trimIndent(),
            defenseRule = "Jangan pakai tanggal lahir — gunakan minimal 12 karakter acak + 2FA.",
            practiceLessonId = "CODE_SMA_1",
            defaultLikes = 18400
        ),
        HackerReelEpisode(
            id = "REEL_SQLI",
            creatorHandle = "@qwer.appsec",
            badgeTag = "SQL DEFENSE • 02",
            title = "Trik Hacker Login Tanpa Password (' OR 1=1) & Cara Nutupnya!",
            level = EducationLevel.KAMPUS,
            visualMode = ReelVisualMode.SQL_INJECTION,
            captionSimple = "Kalau kode web menggabung ketikan user langsung ke database, penjahat bisa menipu pintu login. Tutup pakai tanda '?'!",
            captionPro = "CWE-89 SQL Injection via string concatenation vs PreparedStatement parameterized binding.",
            terminalScript = """
                # BAHAYA (Tanpa Pelindung):
                SELECT * FROM users WHERE pass='' OR '1'='1'--'
                [ALERT] Hacker lolos jadi ADMIN tanpa sandi!

                # PERISAI QWER (Parameterized Query):
                db.prepare("SELECT * FROM users WHERE pass = ?")
                [SHIELD] Payload dianggap teks biasa -> DITOLAK!
            """.trimIndent(),
            defenseRule = "Selalu gunakan Prepared Statement (?) — jangan pernah gabung SQL dengan '+'!",
            practiceLessonId = "CODE_KAMPUS_1",
            defaultLikes = 24900
        ),
        HackerReelEpisode(
            id = "REEL_SNIFF",
            creatorHandle = "@qwer.net",
            badgeTag = "WIFI SHIELD • 03",
            title = "Bahaya WiFi Gratis Tanpa Gembok HTTPS (Packet Sniffing)",
            level = EducationLevel.SMP,
            visualMode = ReelVisualMode.PACKET_TLS,
            captionSimple = "Di website http:// biasa, data ketikanmu terbaca jelas di udara. Pastikan selalu ada gembok https:// TLS!",
            captionPro = "Inspeksi paket MITM plaintext HTTP/1.1 vs cipher suite terenkripsi TLS 1.3 ECDHE-AES-GCM.",
            terminalScript = """
                $ tcpdump -i wlan0 port 80
                [HTTP POLOS] POST /login user=budi&pass=kopi123  <-- BOCOR!
                ------------------------------------------------
                $ tcpdump -i wlan0 port 443
                [TLS 1.3] 0x9F 0xA4 0x7E 0x11 ... [TERENKRIPSI] <-- AMAN!
            """.trimIndent(),
            defenseRule = "Selalu wajibkan HTTPS + HSTS; jangan login akun penting lewat link http://.",
            practiceLessonId = "SRV_SMA_1",
            defaultLikes = 15200
        ),
        HackerReelEpisode(
            id = "REEL_NMAP",
            creatorHandle = "@qwer.server",
            badgeTag = "PORT RECON • 04",
            title = "Scan Pintu Server (Port 23 Telnet) & Kunci Pakai Firewall UFW",
            level = EducationLevel.SMA_SMK,
            visualMode = ReelVisualMode.PORT_SCAN,
            captionSimple = "Server punya ribuan pintu port! Tutup pintu tua berbahaya seperti port 23 pakai satpam Firewall UFW.",
            captionPro = "Least-privilege server hardening: identifikasi port terbuka via ss/nmap lalu blokir dengan UFW.",
            terminalScript = """
                $ ss -tulpn
                443/tcp   HTTPS   [AMAN]
                23/tcp    TELNET  [BAHAYA! Terbuka tanpa enkripsi]
                $ ufw deny 23/tcp && ufw enable
                [OK] Pintu 23 dikunci rapat! Firewall UFW AKTIF.
            """.trimIndent(),
            defenseRule = "Sisakan hanya port yang benar-benar dibutuhkan (443 HTTPS) & nyalakan UFW.",
            practiceLessonId = "SRV_SMP_1",
            defaultLikes = 21300
        ),
        HackerReelEpisode(
            id = "REEL_PHISH",
            creatorHandle = "@qwer.guard",
            badgeTag = "ANTI-PHISHING • 05",
            title = "Cara Bongkar Link Palsu Hadiah Kuota / Typo Domain 3 Detik!",
            level = EducationLevel.SD_MI,
            visualMode = ReelVisualMode.PHISHING_SCAN,
            captionSimple = "Lihat huruf angka mirip huruf! 'g00gle' pakai angka nol, bukan huruf o. Jangan klik link iming-iming hadiah!",
            captionPro = "Deteksi homograph/typosquatting, TLD berisiko (.xyz/.tk), dan trik kredensial '@'.",
            terminalScript = """
                SCAN: https://accounts.g00gle-security.tk/claim
                [!] Typo Terdeteksi : "g00gle" (pakai angka 00!)
                [!] Ekstensi Asing  : ".tk" (bukan google.com)
                [!] Kata Pancingan  : "claim"
                [VERDICT] RISIKO 92/100 -> JANGAN DIKLIK!
            """.trimIndent(),
            defenseRule = "Ketik alamat situs resmi secara manual; cek ejaan domain huruf per huruf.",
            practiceLessonId = "CODE_SD_1",
            defaultLikes = 31500
        ),
        HackerReelEpisode(
            id = "REEL_XSS",
            creatorHandle = "@qwer.dev",
            badgeTag = "XSS SHIELD • 06",
            title = "Jangan Pakai innerHTML! Skrip Jahat Bisa Curi Cookie Akunmu",
            level = EducationLevel.SMP,
            visualMode = ReelVisualMode.XSS_BLOCK,
            captionSimple = "Memakai innerHTML bikin kode asing ikut jalan di layar. Ganti ke textContent supaya cuma tampil jadi tulisan aman!",
            captionPro = "Mitigasi DOM XSS (OWASP A03 / CWE-79) dengan textContent + Content-Security-Policy.",
            terminalScript = """
                const bio = "<img src=x onerror=curiAkun()>";
                // SALAH: element.innerHTML = bio;  -> SKRIP JALAN!
                // BENAR: element.textContent = bio;
                [DOM_SHIELD] Tag HTML dinetralkan menjadi teks polos!
            """.trimIndent(),
            defenseRule = "Gunakan textContent atau escaping HTML untuk semua teks input dari pengguna.",
            practiceLessonId = "CODE_SMP_1",
            defaultLikes = 19800
        )
    )

    fun rankForXp(xp: Int): String = when {
        xp >= 450 -> "CYBER SENTINEL"
        xp >= 300 -> "SOC OPERATOR"
        xp >= 150 -> "JUNIOR ANALYST"
        else -> "CADET TRAINEE"
    }
}
