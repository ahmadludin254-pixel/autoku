package com.autoku.app

import android.content.Context
import android.content.Intent
import android.accessibilityservice.AccessibilityService
import android.media.AudioAttributes
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.widget.Toast
import org.mozilla.javascript.ScriptableObject
import org.mozilla.javascript.Context as Rhino

class LayarApi {
    private fun semua(): List<String> = AutoService.instance?.bacaLayar() ?: emptyList()
    fun baca(): String = semua().joinToString("\n")
    fun ada(teks: String): Boolean = semua().any { it.contains(teks, true) }
    fun klik(teks: String): Boolean = AutoService.instance?.klikPasti(teks, 1) ?: false
    fun daftar(): String = AutoService.instance?.daftarElemen() ?: "[]"
    fun paket(): String = AutoService.instance?.paketAktif() ?: ""
    fun foto(nama: String, bersih: Boolean): String {
        val nm = if (nama == "undefined" || nama.isEmpty()) "foto" else nama
        if (bersih) {
            BubbleManager.tampilSemua(false)
            Thread.sleep(400)
        }
        val h = AutoService.instance?.ambilFoto(nm) ?: ""
        if (bersih) BubbleManager.tampilSemua(true)
        return h
    }
    fun klikKe(teks: String, n: Int): Boolean = AutoService.instance?.klikPasti(teks, n) ?: false
    fun ketukTeks(teks: String, n: Int): Boolean = AutoService.instance?.ketukTeks(teks, n) ?: false
    fun posisi(teks: String): String = AutoService.instance?.posisiTeks(teks) ?: ""
    fun ketuk(x: Int, y: Int): Boolean = AutoService.instance?.ketukTitik(x, y) ?: false
    fun geser(x1: Int, y1: Int, x2: Int, y2: Int, d: Int): Boolean = AutoService.instance?.geserLayar(x1, y1, x2, y2, d) ?: false
}

class AppApi(private val c: Context, private val sumber: String = "") {
    private val ui = Handler(Looper.getMainLooper())
    fun log(pesan: String, level: String) {
        LogStore.tambah(c, level, if (sumber.isEmpty()) "script" else sumber, pesan)
    }
    fun jsWeb(kode: String): String = BrowserBridge.js(kode)
    fun urlWeb(): String = BrowserBridge.url()
    fun bukaWeb(alamat: String) {
        BrowserBridge.buka(c.applicationContext, alamat)
    }
    fun muatUlangWeb() {
        BrowserBridge.muatUlang()
    }
    fun salinTeks(teks: String): Boolean {
        val latch = java.util.concurrent.CountDownLatch(1)
        var ok = false
        ui.post {
            try {
                val cm = c.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                cm.setPrimaryClip(android.content.ClipData.newPlainText("AutoKu", teks))
                ok = true
            } catch (e: Exception) {
            }
            latch.countDown()
        }
        latch.await(2, java.util.concurrent.TimeUnit.SECONDS)
        return ok
    }
    fun simpan(k: String, v: String) {
        c.getSharedPreferences("autoku_data", Context.MODE_PRIVATE).edit().putString(k, v).apply()
    }
    fun ambil(k: String): String = c.getSharedPreferences("autoku_data", Context.MODE_PRIVATE).getString(k, "") ?: ""
    fun dp(n: Int): Int = (n * c.resources.displayMetrics.density).toInt()
    fun lebar(): Int = c.resources.displayMetrics.widthPixels
    fun tinggi(): Int = c.resources.displayMetrics.heightPixels
    fun bukaApp(paket: String): Boolean {
        val i = c.packageManager.getLaunchIntentForPackage(paket) ?: return false
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        c.startActivity(i)
        return true
    }
    fun bukaAutoKu(): Boolean = bukaApp("com.autoku.app")
    fun beranda(): Boolean = AutoService.instance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_HOME) ?: false
    fun kembali(): Boolean = AutoService.instance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_BACK) ?: false
    fun terbaru(): Boolean = AutoService.instance?.performGlobalAction(AccessibilityService.GLOBAL_ACTION_RECENTS) ?: false
    fun toast(t: String) {
        ui.post { Toast.makeText(c, t, Toast.LENGTH_LONG).show() }
    }
    fun getar(ms: Int) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        val a = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE), a)
    }
    fun tunggu(ms: Int) {
        Thread.sleep(ms.toLong())
    }
    fun bubbleTeks(s: String) {
        Status.onTeks?.invoke(s)
    }
}

object Mesin {
    const val PRELUDE =
        "var globalThis=this;" +
        "function toast(t){app.toast(String(t))}" +
        "function getar(ms){app.getar(ms)}" +
        "function tunggu(ms){app.tunggu(ms)}" +
        "function bubbleTeks(s){app.bubbleTeks(String(s))}" +
        "function bukaApp(p){return app.bukaApp(String(p))}" +
        "function bukaAutoKu(){return app.bukaAutoKu()}" +
        "function beranda(){return app.beranda()}" +
        "function kembali(){return app.kembali()}" +
        "function terbaru(){return app.terbaru()}" +
        "function klik(t){return layar.klik(String(t))}" +
        "function klikKe(t,n){return layar.klikKe(String(t),n)}" +
        "function ada(t){return layar.ada(String(t))}" +
        "function ketuk(x,y){return layar.ketuk(x,y)}" +
        "function ketukTeks(t,n){return layar.ketukTeks(String(t),(n?n:1))}" +
        "function posisi(t){return layar.posisi(String(t))}" +
        "function daftarLayar(){return JSON.parse(String(layar.daftar()))}" +
        "function paket(){return String(layar.paket())}" +
        "function simpan(k,v){app.simpan(String(k),String(v))}" +
        "function ambil(k){return String(app.ambil(String(k)))}" +
        "function dp(n){return app.dp(n)}" +
        "function lebarPx(){return app.lebar()}" +
        "function tinggiPx(){return app.tinggi()}" +
        "function foto(n,b){return String(layar.foto(String(n),b!==false))}" +
        "function geser(x1,y1,x2,y2,d){return layar.geser(x1,y1,x2,y2,(d===undefined?300:d))}" +
        "function salinTeks(t){return app.salinTeks(String(t))}"

    fun jalankan(c: Context, kode: String, pemilik: String = "") {
        Thread {
            val cx = Rhino.enter()
            try {
                cx.optimizationLevel = -1
                cx.languageVersion = Rhino.VERSION_ES6
                cx.wrapFactory.isJavaPrimitiveWrap = false
                val scope = cx.initStandardObjects()
                ScriptableObject.putProperty(scope, "layar", Rhino.javaToJS(LayarApi(), scope))
                ScriptableObject.putProperty(scope, "app", Rhino.javaToJS(AppApi(c), scope))
                ScriptableObject.putProperty(scope, "bubble", Rhino.javaToJS(BubbleApi(c, pemilik), scope))
                cx.evaluateString(scope, PRELUDE, "prelude", 1, null)
                cx.evaluateString(scope, kode, "script", 1, null)
            } catch (e: Throwable) {
                Status.onTeks?.invoke("E")
                AppApi(c).toast("Error script: " + e.toString())
            } finally {
                Rhino.exit()
            }
        }.start()
    }
}

class BubbleApi(private val c: Context, private val pemilik: String) {
    private fun k(id: String): String = pemilik + "|" + id
    fun buat(id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        BubbleManager.buat(c.applicationContext, k(id), html, x, y, w, h)
    }
    fun set(id: String, html: String) {
        BubbleManager.set(k(id), html)
    }
    fun hapus(id: String) {
        BubbleManager.hapus(k(id))
    }
    fun kotak(id: String, x: Int, y: Int, w: Int, h: Int) {
        BubbleManager.kotak(c.applicationContext, k(id), x, y, w, h)
    }
    fun label(id: String, x: Int, y: Int, teks: String) {
        BubbleManager.label(c.applicationContext, k(id), x, y, teks)
    }
    fun posisi(id: String): String = BubbleManager.posisi(k(id))
    fun diketuk(id: String): Boolean = BubbleManager.diketuk(k(id))
    fun tampil(id: String, ya: Boolean) {
        BubbleManager.tampil(k(id), ya)
    }
    fun kartu(id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        BubbleManager.kartu(c.applicationContext, k(id), html, x, y, w, h)
    }
    fun aksi(id: String): String = BubbleManager.aksi(k(id))
    fun tangkap(id: String) {
        BubbleManager.tangkap(c.applicationContext, k(id))
    }
    fun ketukanBaru(id: String): String = BubbleManager.ketukanBaru(k(id))
    fun kartuInput(id: String, html: String, x: Int, y: Int, w: Int, h: Int) {
        BubbleManager.kartuInput(c.applicationContext, k(id), html, x, y, w, h)
    }
}
