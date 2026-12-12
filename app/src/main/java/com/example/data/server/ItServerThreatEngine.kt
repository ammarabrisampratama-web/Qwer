package com.example.data.server

import com.example.data.network.NetworkReconScanner
import com.example.data.network.WebSecurityScanner
import com.example.domain.model.EducationLevel
import com.example.domain.model.GlobalCityNode
import com.example.domain.model.GlobalThreatArc
import com.example.domain.model.LiveCveFeedItem
import com.example.domain.model.ServerEduModule
import com.example.domain.model.ServerHealthReport
import com.example.domain.model.Severity
import com.example.domain.model.ThreatVectorCategory
import com.example.domain.model.VirtualServerDefenseState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class ItServerThreatEngine {

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val globalCities: List<GlobalCityNode> = listOf(
        GlobalCityNode("jkt", "Jakarta", "ID", 0.755f, 0.595f),
        GlobalCityNode("sgp", "Singapura", "SG", 0.742f, 0.562f),
        GlobalCityNode("tyo", "Tokyo", "JP", 0.838f, 0.365f),
        GlobalCityNode("fra", "Frankfurt", "DE", 0.525f, 0.285f),
        GlobalCityNode("lon", "London", "UK", 0.482f, 0.268f),
        GlobalCityNode("iad", "Virginia", "US", 0.278f, 0.352f),
        GlobalCityNode("sjc", "Silicon Valley", "US", 0.165f, 0.362f),
        GlobalCityNode("gru", "São Paulo", "BR", 0.345f, 0.675f),
        GlobalCityNode("syd", "Sydney", "AU", 0.865f, 0.725f)
    )

    fun getAllThreatArcs(): List<GlobalThreatArc> {
        val c = globalCities.associateBy { it.id }
        return listOf(
            GlobalThreatArc(
                id = "ARC_1",
                source = c.getValue("iad"),
                target = c.getValue("jkt"),
                category = ThreatVectorCategory.DDOS,
                protocolPort = "UDP/443 • SYN Flood",
                severity = Severity.CRITICAL,
                simpleNote = "Ribuan komputer robot mencoba membanjiri pintu server Jakarta agar situs lambat — dicegat oleh Cloudflare/WAF!",
                proNote = "L7 HTTPS & SYN Flood terdeteksi menuju edge Jakarta; mitigasi aktif via rate-limit & Anycast scrubbing."
            ),
            GlobalThreatArc(
                id = "ARC_2",
                source = c.getValue("fra"),
                target = c.getValue("sgp"),
                category = ThreatVectorCategory.SSH_BRUTE,
                protocolPort = "TCP/22 • SSH Bot",
                severity = Severity.HIGH,
                simpleNote = "Robot penebak password mencoba menebak kunci admin server Singapura — otomatis diblokir Fail2Ban.",
                proNote = "Automated credential stuffing ke daemon OpenSSH port 22/tcp; IP penyerang masuk jail Fail2Ban."
            ),
            GlobalThreatArc(
                id = "ARC_3",
                source = c.getValue("lon"),
                target = c.getValue("tyo"),
                category = ThreatVectorCategory.WEB_SQLI,
                protocolPort = "HTTPS/443 • SQLi Probe",
                severity = Severity.HIGH,
                simpleNote = "Penyerang mencoba menyelipkan kode SQL nakal ke form login web Tokyo — ditolak oleh Parameterized Query.",
                proNote = "Payload OWASP A03 `' UNION SELECT` dipindai pada endpoint /login; WAF & PreparedStatement memblokir."
            ),
            GlobalThreatArc(
                id = "ARC_4",
                source = c.getValue("gru"),
                target = c.getValue("jkt"),
                category = ThreatVectorCategory.PHISHING,
                protocolPort = "SMTP/HTTPS • Spoof",
                severity = Severity.MEDIUM,
                simpleNote = "Email & link hadiah palsu mengatasnamakan sekolah/bank dikirim ke pengguna — diblokir oleh SPF & DMARC!",
                proNote = "Domain spoofing gagal verifikasi SPF/DMARC (p=reject) dan ditandai oleh mesin anti-phishing QWER."
            ),
            GlobalThreatArc(
                id = "ARC_5",
                source = c.getValue("sjc"),
                target = c.getValue("fra"),
                category = ThreatVectorCategory.DDOS,
                protocolPort = "UDP/53 • DNS Amp",
                severity = Severity.HIGH,
                simpleNote = "Lalu lintas DNS raksasa diarahkan ke pusat data Eropa, namun ditahan oleh DNSSEC & firewall.",
                proNote = "Upaya refleksi DNS ANY query ke node Frankfurt; response rate limiting (RRL) memotong amplifikasi."
            ),
            GlobalThreatArc(
                id = "ARC_6",
                source = c.getValue("tyo"),
                target = c.getValue("syd"),
                category = ThreatVectorCategory.SSH_BRUTE,
                protocolPort = "TCP/22 & 23 • Telnet",
                severity = Severity.CRITICAL,
                simpleNote = "Pemindai internet mencari server yang lupa mengunci Telnet/SSH lama — wajib ditutup pakai UFW!",
                proNote = "Port-sweep otomatis mencari port 23/tcp (Telnet tidak terenkripsi) dan SSH tanpa key-auth."
            ),
            GlobalThreatArc(
                id = "ARC_7",
                source = c.getValue("sgp"),
                target = c.getValue("iad"),
                category = ThreatVectorCategory.WEB_SQLI,
                protocolPort = "HTTPS/443 • XSS",
                severity = Severity.MEDIUM,
                simpleNote = "Percobaan menyisipkan tag <script> berbahaya ke kolom komentar web — aman karena memakai textContent.",
                proNote = "Reflected XSS vector terdeteksi pada query parameter; Content-Security-Policy & DOM encoding aktif."
            )
        )
    }

    suspend fun fetchLiveGlobalThreatFeed(): List<LiveCveFeedItem> = withContext(Dispatchers.IO) {
        val fetched = runCatching {
            val req = Request.Builder()
                .url("https://www.cisa.gov/sites/default/files/feeds/known_exploited_vulnerabilities.json")
                .header("User-Agent", "QwerCyberSOC/3.0")
                .get()
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("CISA HTTP ${resp.code}")
                val raw = resp.body?.string().orEmpty()
                val root = JSONObject(raw)
                val vulns = root.optJSONArray("vulnerabilities") ?: return@use emptyList()
                val out = mutableListOf<LiveCveFeedItem>()
                // KEV feed often appends newest at the end or orders by dateAdded
                val indices = (0 until vulns.length()).map { idx ->
                    idx to (vulns.optJSONObject(idx)?.optString("dateAdded") ?: "")
                }.sortedByDescending { it.second }.take(6)

                indices.forEach { (idx, _) ->
                    val obj = vulns.optJSONObject(idx) ?: return@forEach
                    out += LiveCveFeedItem(
                        cveId = obj.optString("cveID", "CVE-UNKNOWN"),
                        vendorProduct = "${obj.optString("vendorProject")} • ${obj.optString("product")}".trim(' ', '•'),
                        title = obj.optString("vulnerabilityName", "Kerentanan Kritis Server/App"),
                        dateAdded = obj.optString("dateAdded", "-"),
                        shortSummary = obj.optString("shortDescription", "Celah keamanan aktif tereksploitasi di internet."),
                        mitigation = obj.optString("requiredAction", "Segera perbarui patch resmi vendor."),
                        isLiveFromFeed = true
                    )
                }
                out
            }
        }.getOrNull().orEmpty()

        if (fetched.isNotEmpty()) return@withContext fetched

        // Curated real CISA KEV fallback advisories when offline
        listOf(
            LiveCveFeedItem(
                cveId = "CVE-2024-6387",
                vendorProduct = "OpenSSH • Linux Server",
                title = "regreSSHion OpenSSH Server RCE Risk",
                dateAdded = "Katalog KEV",
                shortSummary = "Celah pada layanan OpenSSH port 22 di server Linux yang memungkinkan pengambilalihan akses root jarak jauh jika belum dipatch.",
                mitigation = "Perbarui OpenSSH versi terbaru & batasi port 22 dengan UFW + Fail2Ban.",
                isLiveFromFeed = false
            ),
            LiveCveFeedItem(
                cveId = "CVE-2024-3094",
                vendorProduct = "XZ Utils • Supply Chain",
                title = "Backdoor Pustaka Kompresi pada SSHD",
                dateAdded = "Katalog KEV",
                shortSummary = "Sisipan kode berbahaya pada dependensi sistem yang dapat membajak proses autentikasi SSH server.",
                mitigation = "Audit dependensi container/OS & gunakan image Docker minimal resmi.",
                isLiveFromFeed = false
            ),
            LiveCveFeedItem(
                cveId = "CVE-2023-44487",
                vendorProduct = "HTTP/2 • Web & Reverse Proxy",
                title = "HTTP/2 Rapid Reset DDoS Flood",
                dateAdded = "Katalog KEV",
                shortSummary = "Serangan DDoS global berkecepatan tinggi yang membanjiri server web Nginx/CDN dengan pembatalan stream HTTP/2.",
                mitigation = "Update Nginx/Reverse Proxy, terapkan rate-limit, dan aktifkan proteksi WAF/CDN.",
                isLiveFromFeed = false
            ),
            LiveCveFeedItem(
                cveId = "CVE-2021-44228",
                vendorProduct = "Apache Log4j2 • Enterprise Server",
                title = "Log4Shell Remote Code Execution",
                dateAdded = "Katalog KEV",
                shortSummary = "Celah legendaris di mana server mengeksekusi teks berbahaya yang tercatat di file log.",
                mitigation = "Upgrade pustaka logging & isolasi akses keluar (egress firewall) server.",
                isLiveFromFeed = false
            )
        )
    }

    suspend fun probeRealServerHealth(
        domainOrUrl: String,
        webScanner: WebSecurityScanner,
        reconScanner: NetworkReconScanner,
        onTelemetry: (String) -> Unit = {}
    ): Result<ServerHealthReport> = coroutineScope {
        runCatching {
            val cleanHost = domainOrUrl.trim()
                .removePrefix("https://")
                .removePrefix("http://")
                .substringBefore("/")
                .substringBefore(":")
            require(cleanHost.isNotBlank() && cleanHost.contains(".")) {
                "Masukkan nama domain server yang valid (cth: qwer.dev)."
            }

            onTelemetry("[SRV_HEALTH] Memulai diagnostik kesehatan server nyata untuk $cleanHost...")
            val webDeferred = async { webScanner.auditTarget(domainOrUrl, onTelemetry) }
            val dnsDeferred = async { reconScanner.resolveDnsAndAudit(cleanHost, onTelemetry) }
            val portDeferred = async { reconScanner.probeAuthorizedPorts(cleanHost) }

            val web = webDeferred.await().getOrThrow()
            val dns = dnsDeferred.await().getOrNull()
            val ports = portDeferred.await().getOrDefault(emptyList())

            val riskyOpenPorts = ports.filter { it.isOpen && it.port !in listOf(80, 443) }
            var healthScore = web.score
            if (!web.serverBanner.isNullOrBlank() && web.serverBanner.any { it.isDigit() }) {
                healthScore -= 5
            }
            if (!web.poweredByBanner.isNullOrBlank()) {
                healthScore -= 5
            }
            if (riskyOpenPorts.isNotEmpty()) {
                healthScore -= (riskyOpenPorts.size * 8).coerceAtMost(24)
            }
            val finalScore = healthScore.coerceIn(0, 100)

            val simpleVerdict = when {
                finalScore >= 85 && riskyOpenPorts.isEmpty() ->
                    "SEHAT & KUAT! Mesin server merespons cepat (${web.latencyMs}ms), memakai gembok HTTPS, dan pintu rahasianya terkunci aman."
                finalScore >= 65 ->
                    "CUKUP BAIK, PERLU PERBAIKAN RINGAN. Server menyala (${web.latencyMs}ms), namun masih ada detail teknis seperti banner versi atau DNS email yang bisa diperkuat."
                else ->
                    "WASPADA! Ada pintu layanan yang terbuka atau pengaturan keamanan server belum lengkap. Segera rapikan firewall & HTTPS."
            }

            val proNotes = mutableListOf<String>()
            proNotes += "HTTP ${web.statusCode} (${web.protocol}) • Latensi ${web.latencyMs}ms • TLS: ${web.tlsInfo?.protocol ?: "Tidak aktif"}"
            proNotes += if (web.serverBanner.isNullOrBlank()) {
                "Server banner tersembunyi (server_tokens off — bagus)."
            } else {
                "Banner Server terekspos: '${web.serverBanner}' — disarankan sembunyikan versi."
            }
            if (dns != null) {
                proNotes += "DNS Email Posture: SPF=${dns.emailAudit.hasSpf}, DMARC=${dns.emailAudit.hasDmarc}, CAA=${dns.emailAudit.hasCaa}"
            }
            val openList = ports.filter { it.isOpen }.joinToString { "${it.port}/${it.serviceName}" }
            proNotes += if (openList.isNotBlank()) "Port responsif terdeteksi: $openList" else "Hanya layanan HTTP/DNS standar yang merespons."

            onTelemetry("[SRV_DONE] Skor kesehatan server $cleanHost: $finalScore/100 (${web.latencyMs}ms)")

            ServerHealthReport(
                host = cleanHost,
                finalUrl = web.finalUrl,
                httpStatus = web.statusCode,
                latencyMs = web.latencyMs,
                serverBanner = web.serverBanner,
                poweredByBanner = web.poweredByBanner,
                tlsProtocol = web.tlsInfo?.protocol,
                hasSpf = dns?.emailAudit?.hasSpf == true,
                hasDmarc = dns?.emailAudit?.hasDmarc == true,
                hasCaa = dns?.emailAudit?.hasCaa == true,
                openPorts = ports,
                score = finalScore,
                simpleVerdict = simpleVerdict,
                proNotes = proNotes
            )
        }
    }

    fun getServerEduModule(level: EducationLevel): ServerEduModule = when (level) {
        EducationLevel.SD_MI -> ServerEduModule(
            level = level,
            headline = "Mengenal Komputer Server Seperti Perpustakaan Raksasa",
            analogySimple = "Bayangkan Server adalah komputer super kuat yang menyala 24 jam untuk mengirim video, game, dan halaman web ke HP kamu dengan aman.",
            points = listOf(
                "Saat mengetik alamat website (contoh: sekolah.sch.id), HP kamu mengetuk pintu Server lewat internet.",
                "Pintu 443 (HTTPS) adalah jalur aman bergembok. Pintu 23 (Telnet) adalah pintu tua tanpa gembok yang wajib ditutup.",
                "Firewall (UFW) bertugas seperti satpam di depan gedung server yang hanya mengizinkan tamu baik masuk."
            ),
            keyPorts = listOf("443 = HTTPS Aman", "80 = HTTP Biasa", "22 = SSH Admin", "23 = Telnet (Tutup!)"),
            sampleCommand = "systemctl status nginx"
        )
        EducationLevel.SMP -> ServerEduModule(
            level = level,
            headline = "Firewall UFW & Menutup Port Berbahaya di Server",
            analogySimple = "Di server Linux, setiap layanan membuka satu pintu (Port). Tugas kita mengunci pintu yang tidak perlu memakai Firewall UFW.",
            points = listOf(
                "Kunci Pintu Lama: Perintah 'ufw deny 23/tcp' menutup port Telnet agar data login tidak melintas tanpa enkripsi.",
                "Buka Jalur Aman: Perintah 'ufw allow 443/tcp' hanya membuka akses web HTTPS terenkripsi bagi pengunjung.",
                "Pantau Aktivitas: Periksa port aktif dengan 'ss -tulpn' dan cek log serangan masuk di '/var/log/auth.log'."
            ),
            keyPorts = listOf("22/TCP = SSH", "80/443 = Web Nginx", "3306 = MySQL DB (Privat!)"),
            sampleCommand = "ufw enable"
        )
        EducationLevel.SMA_SMK -> ServerEduModule(
            level = level,
            headline = "Administrasi Linux, Izin File (.env), & Nginx Reverse Proxy",
            analogySimple = "Admin IT wajib menyimpan file rahasia database (.env) dengan izin pribadi chmod 600 dan menyembunyikan versi server agar penyerang tidak mudah menebak celah.",
            points = listOf(
                "Lindungi File Rahasia: Jalankan 'chmod 600 .env' agar hanya akun pemilik server yang dapat membaca kunci API & sandi database.",
                "Sembunyikan Sidik Jari Web: Aktifkan 'server_tokens off;' dan header HSTS di konfigurasi Nginx Reverse Proxy.",
                "Blokir Bot Otomatis: Gunakan Fail2Ban untuk memblokir alamat IP bot yang gagal login SSH berkali-kali."
            ),
            keyPorts = listOf("chmod 600 = Privat Pemilik", "Nginx 443 -> App 8080", "Fail2Ban = Anti Brute-Force"),
            sampleCommand = "chmod 600 .env"
        )
        EducationLevel.KAMPUS -> ServerEduModule(
            level = level,
            headline = "Hardening Docker, SSH Zero-Trust & SOC Telemetry",
            analogySimple = "Di level Kampus & Industri, aplikasi berjalan di dalam kontainer terisolasi (Docker non-root) dengan SSH berbasis kunci kriptografi dan audit CVE berkala.",
            points = listOf(
                "Prinsip Least Privilege: Tambahkan 'USER appuser' di Dockerfile agar proses web tidak pernah berjalan sebagai root.",
                "SSH Tanpa Password: Matikan login root ('PermitRootLogin no') dan wajibkan autentikasi Public Key Ed25519.",
                "Audit & Patch Rutin: Padukan cek HTTP/TLS, DNSSEC, dan katalog CISA KEV CVE untuk menutup celah kritis lebih cepat."
            ),
            keyPorts = listOf("Docker Non-Root", "SSH Ed25519 Only", "CISA KEV Patching", "DNSSEC + CAA"),
            sampleCommand = "fail2ban-client status"
        )
    }

    fun executeTerminalCommand(
        rawCommand: String,
        current: VirtualServerDefenseState
    ): VirtualServerDefenseState {
        val cmd = rawCommand.trim()
        if (cmd.isEmpty()) return current

        if (cmd.equals("clear", ignoreCase = true)) {
            return current.copy(
                terminalHistory = listOf("Terminal dibersihkan. Ketik 'help' untuk daftar perintah SysAdmin.")
            )
        }

        val normalized = cmd.lowercase()
        var next = current
        val outputLines = mutableListOf("root@qwer-server:~# $cmd")

        when {
            normalized == "help" -> {
                outputLines += listOf(
                    "Perintah tersedia di Server Sandbox QWER:",
                    "  whoami / uname -a / uptime  -> Info sistem server Linux",
                    "  df -h / free -m             -> Cek kapasitas disk & RAM",
                    "  ss -tulpn                   -> Cek port server yang sedang terbuka",
                    "  systemctl status nginx      -> Cek layanan web server Nginx",
                    "  ufw status                  -> Cek status Firewall UFW",
                    "  ufw deny 23/tcp             -> Tutup port Telnet berbahaya (Misi 1)",
                    "  ufw allow 443/tcp           -> Izinkan HTTPS port 443",
                    "  ufw enable                  -> Aktifkan Firewall UFW (Misi 2)",
                    "  chmod 600 .env              -> Kunci izin file rahasia .env (Misi 3)",
                    "  server_tokens off           -> Sembunyikan versi Nginx (Misi 4)",
                    "  tail /var/log/auth.log      -> Baca log percobaan login SSH",
                    "  fail2ban-client status      -> Cek jumlah IP penyerang yang diblokir",
                    "  clear                       -> Bersihkan layar"
                )
            }
            normalized == "whoami" -> outputLines += "sysadmin-qwer (UID 1000 • sudoers terbatas)"
            normalized == "uname -a" -> outputLines += "Linux qwer-server 6.8.0-45-generic #45-Ubuntu SMP x86_64 GNU/Linux"
            normalized == "uptime" -> outputLines += "up 42 days, 07:19, 1 user, load average: 0.14, 0.18, 0.12"
            normalized == "df -h" -> outputLines += listOf(
                "Filesystem      Size  Used Avail Use% Mounted on",
                "/dev/vda1        80G   19G   58G  25% /"
            )
            normalized == "free -m" -> outputLines += listOf(
                "               total        used        free      available",
                "Mem:            4096        1120        1890           2760"
            )
            normalized == "ss -tulpn" -> {
                outputLines += "Netid  State   Local Address:Port   Process"
                outputLines += "tcp    LISTEN  0.0.0.0:443          nginx (HTTPS Terenkripsi)"
                outputLines += "tcp    LISTEN  0.0.0.0:22           sshd (SSH Admin)"
                if (!current.telnetBlocked) {
                    outputLines += "tcp    LISTEN  0.0.0.0:23           in.telnetd [PERINGATAN: Port 23 terbuka!]"
                } else {
                    outputLines += "[UFW] Port 23/tcp diblokir oleh kebijakan firewall."
                }
            }
            normalized.startsWith("systemctl status") -> {
                outputLines += listOf(
                    "● nginx.service - QWER High-Performance Reverse Proxy",
                    "   Loaded: loaded (/lib/systemd/system/nginx.service; enabled)",
                    "   Active: active (running) — worker_processes: 4",
                    if (current.nginxHidden) "   Hardening: server_tokens OFF (versi Nginx aman tersembunyi)"
                    else "   Warning: server_tokens ON — jalankan 'server_tokens off'!"
                )
            }
            normalized == "ufw status" -> {
                outputLines += if (current.ufwActive) "Status: active (Firewall melindungi server)" else "Status: inactive [BAHAYA: Jalankan 'ufw enable'!]"
                outputLines += "443/tcp                    ALLOW       Anywhere"
                outputLines += if (current.telnetBlocked) "23/tcp                     DENY        Anywhere (Telnet diblokir)"
                else "23/tcp                     ALLOW       Anywhere [PERINGATAN: Jalankan 'ufw deny 23/tcp'!]"
            }
            normalized == "ufw deny 23/tcp" || normalized == "ufw deny 23" -> {
                next = next.copy(telnetBlocked = true)
                outputLines += listOf(
                    "Rule updated: 23/tcp -> DENY IN Anywhere",
                    "[OK] Port Telnet 23 yang tidak terenkripsi berhasil ditutup!"
                )
            }
            normalized == "ufw allow 443/tcp" || normalized == "ufw allow 443" -> {
                outputLines += "Rule added: 443/tcp -> ALLOW IN (Jalur HTTPS aman dibuka)."
            }
            normalized == "ufw enable" -> {
                next = next.copy(ufwActive = true)
                outputLines += listOf(
                    "Firewall is active and enabled on system startup.",
                    "[OK] Benteng Firewall UFW sekarang AKTIF menjaga server!"
                )
            }
            normalized == "chmod 600 .env" || normalized == "chmod 600 .env.production" -> {
                next = next.copy(envProtected = true)
                outputLines += listOf(
                    "mode of '.env' changed from 0644 (rw-r--r--) to 0600 (rw-------)",
                    "[OK] File kunci rahasia .env kini hanya bisa dibaca oleh pemilik server!"
                )
            }
            normalized.contains("server_tokens off") || normalized == "nginx -t" -> {
                next = next.copy(nginxHidden = true)
                outputLines += listOf(
                    "nginx: the configuration file /etc/nginx/nginx.conf syntax is ok",
                    "[OK] Versi Nginx disembunyikan (server_tokens off) & reload sukses."
                )
            }
            normalized == "tail /var/log/auth.log" || normalized.contains("auth.log") -> {
                outputLines += listOf(
                    "Dec 10 03:11:02 qwer-server sshd[4821]: Failed password for invalid user admin from 198.51.100.44 port 51204 ssh2",
                    "Dec 10 03:11:05 qwer-server sshd[4821]: Failed password for root from 203.0.113.19 port 44120 ssh2",
                    "Dec 10 03:11:08 qwer-server fail2ban.actions[912]: NOTICE [sshd] Ban 198.51.100.44"
                )
            }
            normalized == "fail2ban-client status" -> {
                outputLines += listOf(
                    "Status for the jail: sshd",
                    "|- Currently failed: 2",
                    "|- Total banned IP: 14 bot brute-force diblokir otomatis"
                )
            }
            else -> {
                outputLines += "bash: '$cmd': perintah tidak dikenal di sandbox. Ketik 'help' untuk melihat daftar perintah."
            }
        }

        val allFourDone = next.ufwActive && next.telnetBlocked && next.envProtected && next.nginxHidden
        if (allFourDone && !next.hardeningCompleted) {
            next = next.copy(hardeningCompleted = true)
            outputLines += "[MISSION_COMPLETE] SEMUA 4 LAPIS SERVER AMAN! (+150 XP Bonus SysAdmin)"
        }

        val combined = (next.terminalHistory + outputLines).takeLast(24)
        return next.copy(terminalHistory = combined)
    }
}
