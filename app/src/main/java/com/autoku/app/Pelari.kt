package com.autoku.app

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import org.mozilla.javascript.ScriptableObject
import org.mozilla.javascript.Context as Rhino

class Tugas {
    @Volatile var berhenti = false
    @Volatile var thread: Thread? = null
    @Volatile var nama = ""
}

class StatusTugas(private val t: Tugas) {
    fun aktif(): Boolean = !t.berhenti
}

object Pelari {
    private val jalan = HashMap<String, Tugas>()
    private var ctx: Context? = null
    private val ui = Handler(Looper.getMainLooper())
    private var latarNaik = false
    private var sudahAwal = false

    private fun modeAplikasi(kode: String): Boolean = !Regex("@match\\s+web:").containsMatchIn(kode)

    @Synchronized
    fun mulaiJika(c: Context, id: String) {
        if (jalan.containsKey(id)) return
        val s = ScriptStore.daftar(c).firstOrNull { it.id == id } ?: return
        if (!s.aktif || !modeAplikasi(s.kode)) return
        ctx = c.applicationContext
        val t = Tugas()
        t.nama = s.nama
        jalan[id] = t
        LogStore.tambah(c, "INFO", s.nama, "Script dimulai")
        jalankan(c.applicationContext, s, t)
        latarCek()
    }

    @Synchronized
    fun berhenti(id: String) {
        val t = jalan.remove(id) ?: return
        t.berhenti = true
        ctx?.let { LogStore.tambah(it, "INFO", t.nama, "Script dihentikan") }
        t.thread?.interrupt()
        latarCek()
    }

    fun mulaiUlang(c: Context, id: String) {
        berhenti(id)
        BubbleManager.hapusMilik(id)
        mulaiJika(c, id)
    }

    fun setAktif(c: Context, id: String, aktif: Boolean) {
        ScriptStore.setAktif(c, id, aktif)
        if (aktif) mulaiJika(c, id)
    }

    fun sinkronAwal(c: Context) {
        synchronized(this) {
            if (sudahAwal) return
            sudahAwal = true
        }
        for (s in ScriptStore.daftar(c)) {
            if (s.aktif) mulaiJika(c, s.id)
        }
    }

    private fun latarCek() {
        val c = ctx ?: return
        ui.postDelayed({
            synchronized(this) {
                val perlu = jalan.isNotEmpty()
                try {
                    if (perlu && !latarNaik) {
                        c.startForegroundService(Intent(c, LatarService::class.java))
                        latarNaik = true
                    } else if (!perlu && latarNaik) {
                        c.stopService(Intent(c, LatarService::class.java))
                        latarNaik = false
                    }
                } catch (e: Exception) {
                }
            }
        }, 1500)
    }

    private fun jalankan(c: Context, s: SkripData, t: Tugas) {
        val th = Thread {
            val cx = Rhino.enter()
            try {
                cx.optimizationLevel = -1
                cx.languageVersion = Rhino.VERSION_ES6
                cx.wrapFactory.isJavaPrimitiveWrap = false
                val scope = cx.initStandardObjects()
                ScriptableObject.putProperty(scope, "layar", Rhino.javaToJS(LayarApi(), scope))
                ScriptableObject.putProperty(scope, "app", Rhino.javaToJS(AppApi(c, s.nama), scope))
                ScriptableObject.putProperty(scope, "bubble", Rhino.javaToJS(BubbleApi(c, s.id), scope))
                ScriptableObject.putProperty(scope, "tugas", Rhino.javaToJS(StatusTugas(t), scope))
                cx.evaluateString(scope, Mesin.PRELUDE + "function aktif(){return tugas.aktif()}", "prelude", 1, null)
                cx.evaluateString(scope, PreludeWeb.KODE, "prelude2", 1, null)
                cx.evaluateString(scope, s.kode, "script", 1, null)
                LogStore.tambah(c, "SUCCESS", s.nama, "Script selesai")
            } catch (e: Throwable) {
                if (!t.berhenti) {
                    Status.onTeks?.invoke("E")
                    LogStore.tambah(c, "ERROR", s.nama, e.toString())
                    AppApi(c, s.nama).toast("Error " + s.nama + ": " + e.toString())
                }
            } finally {
                Rhino.exit()
                synchronized(this@Pelari) {
                    if (jalan[s.id] === t) jalan.remove(s.id)
                }
                latarCek()
            }
        }
        t.thread = th
        th.start()
    }
}
