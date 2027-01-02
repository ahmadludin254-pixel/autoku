package com.autoku.app

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private val CKARTU = Color(0xFF121722)
private val CKARTU2 = Color(0xFF171E2C)
private val CGARIS = Color(0xFF1F2227)
private val CTEKS = Color(0xFFF3F4F6)
private val CREDUP = Color(0xFF9CA3AF)
private val CMUTED = Color(0xFF6B7280)
private val CEMERALD = Color(0xFF10B981)
private val CINDIGO = Color(0xFF6366F1)
private val CAMBER = Color(0xFFF59E0B)
private val CINPUT = Color(0xFF0A0D12)

@Composable
fun Beranda(semua: List<SkripData>, versi: Int) {
    val c = LocalContext.current
    var filter by remember { mutableIntStateOf(0) }
    var terbuka by remember { mutableLongStateOf(-1L) }
    val vLog = LogStore.versi.intValue
    val log = remember(vLog) { LogStore.daftar(c) }
    val prefs = c.getSharedPreferences("autoku_data", Context.MODE_PRIVATE)
    val penghasilan = remember(vLog, versi) { prefs.getString("stat_penghasilan", "") ?: "" }
    val tugas = remember(vLog, versi) { prefs.getString("stat_tugas", "") ?: "" }
    val nAktif = semua.count { it.aktif }
    val nError = log.count { it.level == "ERROR" }
    val nSukses = log.count { it.level == "SUCCESS" }
    val tampil = when (filter) {
        1 -> log.filter { it.level == "ERROR" }
        2 -> log.filter { it.level == "WARN" }
        3 -> log.filter { it.level == "SUCCESS" }
        else -> log
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HeaderBeranda(nAktif)
        GridStat(if (penghasilan.isEmpty()) "-" else penghasilan, if (tugas.isEmpty()) "-" else tugas, nAktif)
        PanelBrowser(0)
        PanelBrowser(1)
        JudulLog(nError)
        TabFilter(filter, nSukses) { filter = it }
        ToolbarLog(log)
        if (tampil.isEmpty()) {
            Text("Belum ada log", color = CREDUP, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp))
        }
        for (e in tampil.take(40)) {
            BarisLog(e, terbuka == e.waktu) { terbuka = if (terbuka == e.waktu) -1L else e.waktu }
        }
        if (tampil.size > 40) {
            Text(
                "Menampilkan 40 log terbaru dari " + tampil.size + ". Salin Log menyalin semuanya.",
                color = CMUTED, fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun TombolBrowser(aksi: () -> Unit, isi: @Composable () -> Unit) {
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(CKARTU2).clickable(onClick = aksi),
        contentAlignment = Alignment.Center
    ) {
        isi()
    }
}

@Composable
fun PanelBrowser(n: Int) {
    val c = LocalContext.current
    val s = PeramBan.slot[n]
    val warna = if (n == 0) CEMERALD else CINDIGO
    val r = RoundedCornerShape(16.dp)
    val jeda = s.jeda.value
    var teks by remember(s.alamat.value) { mutableStateOf(s.alamat.value) }
    Column(Modifier.fillMaxWidth().clip(r).background(CKARTU).border(1.dp, CGARIS, r)) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                "B" + (n + 1), color = warna, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(warna.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(10.dp)).background(CINPUT)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = teks,
                    onValueChange = { teks = it },
                    singleLine = true,
                    textStyle = TextStyle(color = CTEKS, fontSize = 12.sp),
                    cursorBrush = SolidColor(warna),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { PeramBan.muat(n, teks) }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Spacer(Modifier.width(6.dp))
            TombolBrowser({ PeramBan.muatUlang(n) }) {
                Icon(Icons.Default.Refresh, "Muat ulang", tint = CREDUP, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(6.dp))
            TombolBrowser({ PeramBan.setJeda(n, !jeda) }) {
                if (jeda) {
                    Icon(Icons.Default.PlayArrow, "Lanjut", tint = CEMERALD, modifier = Modifier.size(20.dp))
                } else {
                    Text("II", color = CAMBER, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.width(6.dp))
            TombolBrowser({
                c.startActivity(Intent(c, BrowserActivity::class.java).putExtra("url", s.alamat.value))
            }) {
                Text("↗", color = CREDUP, fontSize = 16.sp)
            }
        }
        AndroidView(
            factory = { ctx -> PeramBan.pasang(ctx, n) },
            modifier = Modifier.fillMaxWidth().height(280.dp),
            onRelease = { PeramBan.lepas(n) }
        )
        Row(
            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val st = s.status.value
            val wStatus = when (st) {
                "Berjalan" -> CEMERALD
                "Dijeda" -> CAMBER
                else -> CREDUP
            }
            Box(Modifier.size(7.dp).clip(CircleShape).background(wStatus))
            Spacer(Modifier.width(6.dp))
            Text(st, color = wStatus, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.width(10.dp))
            Text(s.judul.value, color = CMUTED, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
