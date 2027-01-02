package com.autoku.app

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

object BrowserBridge {
    private val ui = Handler(Looper.getMainLooper())

    fun js(kode: String): String {
        val wv = (BrowserActivity.webView ?: PeramBan.slot[0].wv) ?: return ""
        val latch = CountDownLatch(1)
        var hasil = ""
        ui.post {
            try {
                wv.evaluateJavascript(kode) { v ->
                    hasil = try {
                        val x = org.json.JSONTokener(v ?: "null").nextValue()
                        if (x == org.json.JSONObject.NULL) "" else x.toString()
                    } catch (e: Exception) {
                        v ?: ""
                    }
                    latch.countDown()
                }
            } catch (e: Exception) {
                latch.countDown()
            }
        }
        latch.await(5, TimeUnit.SECONDS)
        return hasil
    }

    fun url(): String {
        val wv = (BrowserActivity.webView ?: PeramBan.slot[0].wv) ?: return ""
        val latch = CountDownLatch(1)
        var u = ""
        ui.post {
            u = wv.url ?: ""
            latch.countDown()
        }
        latch.await(2, TimeUnit.SECONDS)
        return u
    }

    fun buka(c: Context, alamat: String) {
        val wv = (BrowserActivity.webView ?: PeramBan.slot[0].wv)
        if (wv != null) {
            ui.post { wv.loadUrl(alamat) }
        } else {
            val i = Intent(c, BrowserActivity::class.java)
            i.putExtra("url", alamat)
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            c.startActivity(i)
        }
    }

    fun muatUlang() {
        val wv = (BrowserActivity.webView ?: PeramBan.slot[0].wv) ?: return
        ui.post { wv.reload() }
    }
}
