package com.autoku.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Message
import android.webkit.WebChromeClient
import android.webkit.ValueCallback
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

object Luar {
    private val DALAM = listOf("pr.social")

    fun dalam(url: String): Boolean {
        if (!(url.startsWith("http://") || url.startsWith("https://"))) return false
        val host = Uri.parse(url).host ?: return false
        return DALAM.any { host == it || host.endsWith("." + it) }
    }

    fun tangani(c: Context, url: String): Boolean {
        if (dalam(url)) return false
        buka(c, url)
        return true
    }

    fun buka(c: Context, url: String) {
        try {
            val i = if (url.startsWith("intent:")) {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
            } else {
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            i.addCategory(Intent.CATEGORY_BROWSABLE)
            i.component = null
            i.selector = null
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            c.startActivity(i)
        } catch (e: Exception) {
            val fb = Regex("S\\.browser_fallback_url=([^;]+)").find(url)?.groupValues?.get(1)
            try {
                if (fb != null) {
                    val i = Intent(Intent.ACTION_VIEW, Uri.parse(Uri.decode(fb)))
                    i.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    c.startActivity(i)
                } else {
                    Toast.makeText(c, "Tidak ada aplikasi untuk membuka tautan ini", Toast.LENGTH_LONG).show()
                }
            } catch (e2: Exception) {
                Toast.makeText(c, "Tidak ada aplikasi untuk membuka tautan ini", Toast.LENGTH_LONG).show()
            }
        }
    }
}

class ChromeAutoKu(private val c: Context) : WebChromeClient() {
    override fun onShowFileChooser(webView: WebView?, filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: WebChromeClient.FileChooserParams?): Boolean {
        val a = c as? BrowserActivity ?: return false
        val cb = filePathCallback ?: return false
        a.pemilih?.onReceiveValue(null)
        a.pemilih = cb
        try {
            val i = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT)
            a.startActivityForResult(i, 21)
            return true
        } catch (e: Exception) {
            a.pemilih = null
            cb.onReceiveValue(null)
            return false
        }
    }

    override fun onCreateWindow(view: WebView?, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
        val msg = resultMsg ?: return false
        val t = msg.obj as? WebView.WebViewTransport ?: return false
        val utama = view
        val tmp = WebView(c)
        tmp.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(v: WebView?, r: WebResourceRequest?): Boolean {
                val u = r?.url?.toString() ?: return true
                if (Luar.dalam(u)) utama?.loadUrl(u) else Luar.buka(c, u)
                v?.post { v.destroy() }
                return true
            }
        }
        t.webView = tmp
        msg.sendToTarget()
        return true
    }
}
