package com.autoku.app

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.graphics.Color
import android.media.AudioAttributes
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.CookieManager
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.ValueCallback
import android.net.Uri
import android.content.Intent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast

class Jembatan(private val c: Context) {
    private val ui = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun toast(t: String) {
        ui.post { Toast.makeText(c, t, Toast.LENGTH_LONG).show() }
    }

    @JavascriptInterface
    fun getar(ms: Int) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        val a = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE), a)
    }

    @JavascriptInterface
    fun notifikasi(judul: String, isi: String) {
        val nm = c.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val ch = NotificationChannel("autoku", "AutoKu", NotificationManager.IMPORTANCE_HIGH)
        ch.enableVibration(true)
        nm.createNotificationChannel(ch)
        val n = Notification.Builder(c, "autoku")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(judul)
            .setContentText(isi)
            .setAutoCancel(true)
            .build()
        nm.notify((System.currentTimeMillis() % 100000).toInt(), n)
    }
}

fun cocokWeb(url: String, kode: String): Boolean {
    val pola = Regex("@match\\s+web:(\\S+)").findAll(kode).map { it.groupValues[1] }.toList()
    if (pola.isEmpty()) return false
    val u = url.removePrefix("https://").removePrefix("http://")
    return pola.any { p ->
        val re = Regex("^" + p.split("*").joinToString(".*") { Regex.escape(it) } + "$")
        re.matches(u)
    }
}

private const val PRELUDE_WEB =
    "function toast(t){AutoKu.toast(String(t))}" +
    "function getar(ms){AutoKu.getar(ms)}" +
    "function notifikasi(j,i){AutoKu.notifikasi(String(j),String(i))}" +
    "try{navigator.vibrate=function(p){var m=Array.isArray(p)?p.reduce(function(a,b){return a+b},0):p;AutoKu.getar(m);return true}}catch(e){}"

class BrowserActivity : Activity() {
    private lateinit var wv: WebView
    private lateinit var alamat: EditText
    var pemilih: ValueCallback<Array<Uri>>? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (Build.VERSION.SDK_INT >= 33) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#12151A"))

        val bar = LinearLayout(this)
        bar.orientation = LinearLayout.HORIZONTAL
        val back = Button(this)
        back.text = "←"
        back.setOnClickListener { if (wv.canGoBack()) wv.goBack() }
        alamat = EditText(this)
        alamat.setSingleLine(true)
        alamat.setTextColor(Color.parseColor("#EEF1F5"))
        alamat.imeOptions = EditorInfo.IME_ACTION_GO
        alamat.setOnEditorActionListener { _, a, _ ->
            if (a == EditorInfo.IME_ACTION_GO) {
                muat()
                true
            } else {
                false
            }
        }
        val buka = Button(this)
        buka.text = "Buka"
        buka.setOnClickListener { muat() }
        bar.addView(back)
        bar.addView(alamat, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
        bar.addView(buka)
        root.addView(bar)

        wv = WebView(this)
        wv.settings.javaScriptEnabled = true
        wv.settings.domStorageEnabled = true
        wv.settings.setSupportMultipleWindows(true)
        wv.settings.javaScriptCanOpenWindowsAutomatically = true
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
        wv.addJavascriptInterface(Jembatan(applicationContext), "AutoKu")
        wv.webChromeClient = ChromeAutoKu(this)
        wv.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                val u = request?.url?.toString() ?: return false
                return Luar.tangani(this@BrowserActivity, u)
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                val v = view ?: return
                val u = url ?: return
                alamat.setText(u)
                suntik(v, u)
            }
        }
        root.addView(wv, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        val awal = intent.getStringExtra("url") ?: "https://pr.social/"
        alamat.setText(awal)
        wv.loadUrl(awal)
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 21) {
            pemilih?.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(resultCode, data))
            pemilih = null
        }
    }

    private fun muat() {
        var u = alamat.text.toString().trim()
        if (u.isEmpty()) return
        if (!u.startsWith("http")) u = "https://" + u
        wv.loadUrl(u)
    }

    private fun suntik(view: WebView, url: String) {
        for (s in ScriptStore.daftar(this)) {
            if (s.aktif && cocokWeb(url, s.kode)) {
                view.evaluateJavascript(PRELUDE_WEB + "\n" + s.kode, null)
            }
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (wv.canGoBack()) wv.goBack() else super.onBackPressed()
    }
}
