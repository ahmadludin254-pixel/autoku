package com.autoku.app

import android.annotation.SuppressLint
import android.content.Context
import android.content.MutableContextWrapper
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.mutableStateOf

class SlotBrowser(val nomor: Int) {
    var wv: WebView? = null
    var pembungkus: MutableContextWrapper? = null
    var terakhir: String = ""
    val alamat = mutableStateOf("")
    val status = mutableStateOf("Memuat...")
    val judul = mutableStateOf("")
    val jeda = mutableStateOf(false)
}

class KlienDash(private val c: Context, private val s: SlotBrowser) : WebViewClient() {
    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
        val u = request?.url?.toString() ?: return false
        if (u.startsWith("about:")) return false
        return Luar.tangani(c, u)
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        s.status.value = if (s.jeda.value) "Dijeda" else "Memuat..."
    }

    override fun onPageFinished(view: WebView?, url: String?) {
        val v = view ?: return
        val u = url ?: return
        if (u.startsWith("about:")) {
            s.status.value = "Dijeda"
            return
        }
        s.alamat.value = u
        s.terakhir = u
        s.judul.value = v.title ?: ""
        PeramBan.simpanAlamat(c, s.nomor, u)
        s.status.value = "Berjalan"
        suntikScript(c, v, u, s.nomor + 1)
    }
}

fun suntikScript(c: Context, v: WebView, url: String, nomor: Int) {
    for (sk in ScriptStore.daftar(c)) {
        if (sk.aktif && cocokWeb(url, sk.kode)) {
            v.evaluateJavascript(
                "window.__nomorBrowser=" + nomor + ";" + PRELUDE_WEB + PRELUDE_NOTIF + PRELUDE_LOG + "\n" + sk.kode,
                null
            )
        }
    }
}

object PeramBan {
    val slot = arrayOf(SlotBrowser(0), SlotBrowser(1))
    private var appCtx: Context? = null

    private fun prefs(c: Context) = c.getSharedPreferences("autoku_browser", Context.MODE_PRIVATE)

    fun alamatAwal(c: Context, n: Int): String =
        prefs(c).getString("url" + n, "https://pr.social/") ?: "https://pr.social/"

    fun simpanAlamat(c: Context, n: Int, u: String) {
        prefs(c).edit().putString("url" + n, u).apply()
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun ambil(app: Context, n: Int): WebView {
        val a = app.applicationContext
        appCtx = a
        val s = slot[n]
        val ada = s.wv
        if (ada != null) return ada
        val pb = MutableContextWrapper(a)
        val v = WebView(pb)
        s.pembungkus = pb
        v.settings.javaScriptEnabled = true
        v.settings.domStorageEnabled = true
        v.settings.setSupportMultipleWindows(true)
        v.settings.javaScriptCanOpenWindowsAutomatically = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(v, true)
        v.addJavascriptInterface(Jembatan(a), "AutoKu")
        v.webChromeClient = ChromeAutoKu(a)
        v.webViewClient = KlienDash(a, s)
        val awal = alamatAwal(a, n)
        s.alamat.value = awal
        s.terakhir = awal
        v.loadUrl(awal)
        s.wv = v
        return v
    }

    fun pasang(akt: Context, n: Int): WebView {
        val v = ambil(akt, n)
        (v.parent as? ViewGroup)?.removeView(v)
        slot[n].pembungkus?.setBaseContext(akt)
        return v
    }

    fun lepas(n: Int) {
        val s = slot[n]
        val v = s.wv ?: return
        (v.parent as? ViewGroup)?.removeView(v)
        val a = appCtx ?: return
        s.pembungkus?.setBaseContext(a)
    }

    fun muat(n: Int, alamat: String) {
        var u = alamat.trim()
        if (u.isEmpty()) return
        if (!u.startsWith("http")) u = "https://" + u
        val s = slot[n]
        s.jeda.value = false
        s.status.value = "Memuat..."
        s.wv?.loadUrl(u)
    }

    fun muatUlang(n: Int) {
        val s = slot[n]
        if (s.jeda.value) {
            setJeda(n, false)
        } else {
            s.status.value = "Memuat..."
            s.wv?.reload()
        }
    }

    fun setJeda(n: Int, ya: Boolean) {
        val s = slot[n]
        val v = s.wv ?: return
        if (ya) {
            s.jeda.value = true
            s.status.value = "Dijeda"
            v.loadUrl("about:blank")
        } else {
            s.jeda.value = false
            s.status.value = "Memuat..."
            v.loadUrl(if (s.terakhir.isEmpty()) s.alamat.value else s.terakhir)
        }
    }
}
