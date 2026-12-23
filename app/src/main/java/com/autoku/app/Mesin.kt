package com.autoku.app

import android.content.Context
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
    fun klik(teks: String): Boolean = AutoService.instance?.klikTeks(teks) ?: false
}

class AppApi(private val c: Context) {
    private val ui = Handler(Looper.getMainLooper())
    fun toast(t: String) {
        ui.post { Toast.makeText(c, t, Toast.LENGTH_LONG).show() }
    }
    fun getar(ms: Int) {
        val v = c.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        v.vibrate(VibrationEffect.createOneShot(ms.toLong(), VibrationEffect.DEFAULT_AMPLITUDE))
    }
    fun tunggu(ms: Int) {
        Thread.sleep(ms.toLong())
    }
}

object Mesin {
    private const val PRELUDE =
        "function toast(t){app.toast(String(t))}" +
        "function getar(ms){app.getar(ms)}" +
        "function tunggu(ms){app.tunggu(ms)}"

    fun jalankan(c: Context, kode: String) {
        Thread {
            val cx = Rhino.enter()
            try {
                cx.optimizationLevel = -1
                val scope = cx.initStandardObjects()
                ScriptableObject.putProperty(scope, "layar", Rhino.javaToJS(LayarApi(), scope))
                ScriptableObject.putProperty(scope, "app", Rhino.javaToJS(AppApi(c), scope))
                cx.evaluateString(scope, PRELUDE, "prelude", 1, null)
                cx.evaluateString(scope, kode, "script", 1, null)
            } catch (e: Throwable) {
                AppApi(c).toast("Error script: " + e.toString())
            } finally {
                Rhino.exit()
            }
        }.start()
    }
}
