package com.labok.goat.data.shell

import android.content.Context
import android.os.Build
import android.provider.Settings
import com.labok.goat.data.HiddenApi
import com.labok.goat.data.log.LogRepository
import io.github.muntashirakon.adb.AbsAdbConnectionManager
import io.github.muntashirakon.adb.android.AdbMdns
import java.io.File
import java.math.BigInteger
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.SecureRandom
import java.security.cert.Certificate
import java.security.cert.CertificateFactory
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Date
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.bouncycastle.asn1.x500.X500Name
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder

/**
 * 폰 안 무선 디버깅으로 GOAT 셸 도우미를 띄운다.
 * Shizuku의 「무선 디버깅으로 시작」과 같은 길이다: 처음 한 번 페어링 코드로 이 폰의 adbd와 짝을 맺고([pair]),
 * 그 뒤로는 저장한 키로 자기 자신에게 adb로 붙어([startHelper]) `app_process`로 도우미([HELPER_CLASS])를 셸 권한으로 띄운다.
 * 도우미가 뜨면 GOAT의 ShellBridgeProvider로 바인더를 건네고, [GoatShell]이 그것을 받는다.
 * adb 통신·페어링(TLS·SPAKE2)은 libadb-android(GPL-3.0-or-later OR Apache-2.0)가 한다. 키는 앱 전용 폴더(백업 제외)에만 둔다.
 */
object GoatAdb {
    /** 도우미 클래스(appsize 모듈, R8에서 이름을 지킨다: proguard-rules.pro). */
    const val HELPER_CLASS = "com.labok.goat.data.appsize.DensityServer"
    private const val PREF = "goat_adb"

    /** 도우미를 띄우는 셸 명령(PC 명령과 같은 내용, adb 접두 없이). */
    fun helperCommand(context: Context): String =
        "CLASSPATH=${context.applicationInfo.sourceDir} setsid app_process /system/bin --nice-name=goat_shell $HELPER_CLASS > /data/local/tmp/goat-shell.log 2>&1 &"

    /** 페어링한 적이 있는지(재부팅 뒤 자동 연결 대상인지). */
    fun paired(context: Context) = prefs(context).getBoolean("paired", false)

    /** 무선 디버깅이 켜져 있는지. */
    fun wirelessOn(context: Context) = Settings.Global.getInt(context.contentResolver, "adb_wifi_enabled", 0) == 1

    /**
     * 「페어링 코드로 기기 페어링」 창에 뜬 6자리 [code]로 짝을 맺는다(작업 스레드). 그 창이 떠 있는 동안 페어링 포트를 mDNS로 찾는다.
     * 성공하면 true. 실패는 로그에 남기고 false.
     */
    fun pair(context: Context, code: String, timeoutMs: Long = 10_000): Boolean {
        val log = LogRepository.from(context)
        HiddenApi.exemptAll() // 페어링이 플랫폼 Conscrypt의 숨은 함수(exportKeyingMaterial)를 쓴다
        return runCatching {
            val port = discover(context, AdbMdns.SERVICE_TYPE_TLS_PAIRING, timeoutMs) ?: error("pairing port not found")
            val ok = manager(context).pair("127.0.0.1", port, code.trim())
            if (ok) prefs(context).edit().putBoolean("paired", true).apply()
            ok
        }.onFailure { log.add("GOAT 자체 연결: 페어링 실패(${it.javaClass.simpleName}: ${it.message?.take(80)})") }
            .onSuccess { log.add("GOAT 자체 연결: 페어링 ${if (it) "성공" else "실패"}") }
            .getOrDefault(false)
    }

    /**
     * 저장한 키로 이 폰의 adbd에 붙어 도우미를 띄우고, 도우미가 GOAT에 붙을 때까지 기다린다(작업 스레드).
     * 이미 붙어 있으면 바로 true. 무선 디버깅이 꺼져 있으면 시스템 설정 권한으로 켜 본다(Android 13+ 재부팅 뒤 경로, Shizuku와 같다).
     */
    fun startHelper(context: Context, timeoutMs: Long = 8_000): Boolean {
        if (GoatShell.ready()) return true
        val log = LogRepository.from(context)
        HiddenApi.exemptAll()
        return runCatching {
            if (!wirelessOn(context)) enableWireless(context)
            val m = manager(context)
            if (!m.isConnected && !m.connectTls(context, timeoutMs)) error("connect failed")
            m.openStream("shell:" + helperCommand(context)).use { s -> runCatching { s.openInputStream().readBytes() } }
            runCatching { m.disconnect() }
            val until = System.currentTimeMillis() + timeoutMs
            while (!GoatShell.ready() && System.currentTimeMillis() < until) Thread.sleep(100)
            GoatShell.ready()
        }.onFailure { log.add("GOAT 자체 연결: 도우미 시작 실패(${it.javaClass.simpleName}: ${it.message?.take(80)})") }
            .onSuccess { log.add("GOAT 자체 연결: 도우미 ${if (it) "연결됨" else "응답 없음"}") }
            .getOrDefault(false)
    }

    /**
     * 무선 디버깅을 켠다(시스템 설정 권한 WRITE_SECURE_SETTINGS가 있을 때). 연결 키가 시간 제한 없이 유지되게
     * `adb_allowed_connection_time`도 0으로 둔다(Shizuku 재시작 경로와 같다).
     */
    fun enableWireless(context: Context): Boolean = runCatching {
        val r = context.contentResolver
        Settings.Global.putInt(r, "adb_enabled", 1)
        Settings.Global.putLong(r, "adb_allowed_connection_time", 0L)
        Settings.Global.putInt(r, "adb_wifi_enabled", 1)
    }.getOrDefault(false)

    /** 「페어링 코드로 기기 페어링」 창이 지금 떠 있는지(그 창이 떠 있는 동안만 페어링 포트가 mDNS에 보인다). */
    fun pairingDialogOpen(context: Context, timeoutMs: Long = 1_500): Boolean =
        runCatching { discover(context, AdbMdns.SERVICE_TYPE_TLS_PAIRING, timeoutMs) != null }.getOrDefault(false)

    /** 개발자 옵션이 켜져 있는지(권한 없이 읽을 수 있다). */
    fun developerOn(context: Context) = Settings.Global.getInt(context.contentResolver, Settings.Global.DEVELOPMENT_SETTINGS_ENABLED, 0) == 1

    /** mDNS로 [type] 서비스 포트를 찾는다. 이 폰 주소에서 열린 것만 받는다(libadb AdbMdns가 거른다). */
    private fun discover(context: Context, type: String, timeoutMs: Long): Int? {
        val port = AtomicInteger(-1)
        val latch = CountDownLatch(1)
        val mdns = AdbMdns(context, type) { host, p ->
            if (host != null && p > 0) {
                port.set(p)
                latch.countDown()
            }
        }
        mdns.start()
        try {
            latch.await(timeoutMs, TimeUnit.MILLISECONDS)
        } finally {
            mdns.stop()
        }
        return port.get().takeIf { it > 0 }
    }

    @Volatile private var instance: Manager? = null

    private fun manager(context: Context): Manager = instance ?: synchronized(this) {
        instance ?: Manager(context.applicationContext).also { instance = it }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    /** 키·인증서를 한 번 만들어 앱 전용 폴더(백업 제외)에 두고 계속 쓴다. adbd는 이 키로 GOAT를 알아본다. */
    private class Manager(context: Context) : AbsAdbConnectionManager() {
        private val key: PrivateKey
        private val cert: Certificate

        init {
            api = Build.VERSION.SDK_INT
            val dir = context.noBackupFilesDir
            val keyFile = File(dir, "goat_adb.pk8")
            val certFile = File(dir, "goat_adb.crt")
            if (keyFile.exists() && certFile.exists()) {
                key = KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(keyFile.readBytes()))
                cert = certFile.inputStream().use { CertificateFactory.getInstance("X.509").generateCertificate(it) }
            } else {
                val pair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048, SecureRandom()) }.generateKeyPair()
                val name = X500Name("CN=GOAT")
                val now = System.currentTimeMillis()
                val holder = JcaX509v3CertificateBuilder(
                    name, BigInteger.valueOf(now), Date(now - 86_400_000L), Date(now + 30L * 365 * 86_400_000L), name, pair.public
                ).build(JcaContentSignerBuilder("SHA256withRSA").build(pair.private))
                key = pair.private
                cert = JcaX509CertificateConverter().getCertificate(holder)
                keyFile.writeBytes(key.encoded)
                certFile.writeBytes(cert.encoded)
            }
        }

        override fun getPrivateKey(): PrivateKey = key
        override fun getCertificate(): Certificate = cert
        override fun getDeviceName(): String = "GOAT"
    }
}
