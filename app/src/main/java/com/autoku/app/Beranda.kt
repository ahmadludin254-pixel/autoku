package com.autoku.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val CBG = Color(0xFF0B0E14)
private val CKARTU = Color(0xFF121722)
private val CKARTU2 = Color(0xFF171E2C)
private val CGARIS = Color(0xFF1F2227)
private val CTEKS = Color(0xFFF3F4F6)
private val CREDUP = Color(0xFF9CA3AF)
private val CMUTED = Color(0xFF6B7280)
private val CEMERALD = Color(0xFF10B981)
private val CEMERALD_LEMBUT = Color(0xFF123A32)
private val CROSE = Color(0xFFF43F5E)
private val CAMBER = Color(0xFFF59E0B)
private val CGELAP = Color(0xFF04140E)

@Composable
fun Layar(versi: MutableIntState) {
    val c = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var filterScript by remember { mutableIntStateOf(0) }
    var tick by remember { mutableIntStateOf(0) }
    val semua = remember(versi.intValue, tick) { ScriptStore.daftar(c) }
    val akses = remember(versi.intValue, tick) { AutoService.instance != null }
    val bubble = remember(versi.intValue, tick) { Status.bubbleAktif }
    Column(Modifier.fillMaxSize().background(CBG)) {
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> Beranda(semua, versi.intValue)
                2 -> TabScript(semua, akses, bubble, filterScript, { filterScript = it }) { tick += 1 }
                else -> {
                    val nama = listOf("Beranda", "Tugas", "Script", "Statistik", "Setelan")[tab]
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(nama + " belum tersedia", color = CREDUP, fontSize = 15.sp)
                    }
                }
            }
        }
        NavBawah(tab) { tab = it }
    }
}

@Composable
fun NavBawah(tab: Int, pilih: (Int) -> Unit) {
    val nama = listOf("Beranda", "Tugas", "Script", "Statistik", "Setelan")
    val ikon = listOf(Icons.Default.Home, Icons.Default.CheckCircle, Icons.Default.Menu, Icons.Default.Star, Icons.Default.Settings)
    Column(Modifier.fillMaxWidth().background(CBG)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(CGARIS))
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
            for (i in 0..4) {
                Column(
                    Modifier.weight(1f).clickable { pilih(i) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(ikon[i], nama[i], tint = if (i == tab) CEMERALD else CMUTED, modifier = Modifier.size(22.dp))
                    Text(nama[i], color = if (i == tab) CEMERALD else CMUTED, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun BerandaLama(semua: List<SkripData>, versi: Int) {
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
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { HeaderBeranda(nAktif) }
        item { GridStat(if (penghasilan.isEmpty()) "-" else penghasilan, if (tugas.isEmpty()) "-" else tugas, nAktif) }
        item { JudulLog(nError) }
        item { TabFilter(filter, nSukses) { filter = it } }
        item { ToolbarLog(log) }
        if (tampil.isEmpty()) {
            item { Text("Belum ada log", color = CREDUP, fontSize = 13.sp, modifier = Modifier.padding(vertical = 12.dp)) }
        }
        items(tampil.size) { i ->
            val e = tampil[i]
            BarisLog(e, terbuka == e.waktu) { terbuka = if (terbuka == e.waktu) -1L else e.waktu }
        }
    }
}

@Composable
fun HeaderBeranda(nAktif: Int) {
    val c = LocalContext.current
    val live = nAktif > 0
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(CEMERALD_LEMBUT),
            contentAlignment = Alignment.Center
        ) {
            Text("P", color = CEMERALD, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Plutus", color = CTEKS, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Row(
                    Modifier.clip(RoundedCornerShape(10.dp)).background(if (live) CEMERALD_LEMBUT else CKARTU2)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(6.dp).clip(CircleShape).background(if (live) CEMERALD else CMUTED))
                    Spacer(Modifier.width(5.dp))
                    Text(
                        if (live) "Live" else "Siaga",
                        color = if (live) CEMERALD else CREDUP, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Text("Automation Hub", color = CREDUP, fontSize = 12.sp)
        }
        IkonKecil(Icons.Default.Notifications, "Notifikasi") {
            Toast.makeText(c, "Tidak ada notifikasi baru", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.width(8.dp))
        IkonKecil(Icons.Default.Settings, "Aksesibilitas") {
            c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}

@Composable
fun IkonKecil(ikon: ImageVector, desk: String, aksi: () -> Unit) {
    val r = RoundedCornerShape(12.dp)
    Box(
        Modifier.size(38.dp).clip(r).background(CKARTU).border(1.dp, CGARIS, r).clickable(onClick = aksi),
        contentAlignment = Alignment.Center
    ) {
        Icon(ikon, desk, tint = CREDUP, modifier = Modifier.size(18.dp))
    }
}

@Composable
fun GridStat(penghasilan: String, tugas: String, nAktif: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        KartuStat("Total Penghasilan", penghasilan, CEMERALD, Modifier.weight(1f))
        KartuStat("Tugas Diambil", tugas, CTEKS, Modifier.weight(1f))
        KartuStat("Status", nAktif.toString() + " Aktif", CTEKS, Modifier.weight(1f))
    }
}

@Composable
fun KartuStat(label: String, nilai: String, warna: Color, m: Modifier) {
    val r = RoundedCornerShape(14.dp)
    Column(m.clip(r).background(CKARTU).border(1.dp, CGARIS, r).padding(10.dp)) {
        Text(label, color = CREDUP, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            nilai, color = warna, fontSize = 17.sp, fontWeight = FontWeight.Bold,
            maxLines = 1, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun JudulLog(nError: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            "Log Script & Tugas", color = CTEKS, fontSize = 16.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.weight(1f)
        )
        Text(
            nError.toString() + " Error", color = if (nError > 0) CROSE else CREDUP,
            fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clip(RoundedCornerShape(10.dp))
                .background(if (nError > 0) Color(0x26F43F5E) else CKARTU2)
                .padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TabFilter(filter: Int, nSukses: Int, pilih: (Int) -> Unit) {
    val nama = listOf("Semua", "Error", "Warn", "Sukses")
    val warnaAktif = listOf(CTEKS, CROSE, CAMBER, CEMERALD)
    val r = RoundedCornerShape(12.dp)
    Row(
        Modifier.fillMaxWidth().clip(r).background(CKARTU).border(1.dp, CGARIS, r).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        for (i in 0..3) {
            val on = filter == i
            Box(
                Modifier.weight(1f).height(36.dp).clip(RoundedCornerShape(9.dp))
                    .background(if (on) CKARTU2 else Color.Transparent).clickable { pilih(i) },
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        nama[i], color = if (on) warnaAktif[i] else CREDUP,
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                    )
                    if (i == 3 && nSukses > 0) {
                        Spacer(Modifier.width(4.dp))
                        Text(
                            nSukses.toString(), color = CGELAP, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(CircleShape).background(CEMERALD)
                                .padding(horizontal = 5.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ToolbarLog(log: List<LogItem>) {
    val c = LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        TombolLog("Salin Log") {
            val teks = log.joinToString("\n") { LogStore.format(it) }
            val cm = c.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("Log Plutus", teks))
            Toast.makeText(c, "Log disalin", Toast.LENGTH_SHORT).show()
        }
        TombolLog("Bersihkan") { LogStore.bersihkan(c) }
    }
}

@Composable
fun TombolLog(teks: String, aksi: () -> Unit) {
    val r = RoundedCornerShape(10.dp)
    Text(
        teks, color = CTEKS, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
        modifier = Modifier.clip(r).background(CKARTU).border(1.dp, CGARIS, r).clickable(onClick = aksi)
            .padding(horizontal = 14.dp, vertical = 10.dp)
    )
}

@Composable
fun BarisLog(e: LogItem, terbuka: Boolean, klik: () -> Unit) {
    val warna = when (e.level) {
        "ERROR" -> CROSE
        "WARN" -> CAMBER
        "SUCCESS" -> CEMERALD
        else -> CMUTED
    }
    val label = if (e.level == "SUCCESS") "SUKSES" else e.level
    val waktu = remember(e.waktu) { SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(e.waktu)) }
    val r = RoundedCornerShape(12.dp)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min).clip(r).background(CKARTU).clickable(onClick = klik)) {
        Box(Modifier.width(3.dp).fillMaxHeight().background(warna))
        Column(Modifier.weight(1f).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    label, color = warna, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(warna.copy(alpha = 0.15f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
                Text(waktu, color = CMUTED, fontSize = 11.sp)
                Text(e.sumber, color = CREDUP, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                e.pesan, color = CTEKS, fontSize = 13.sp,
                maxLines = if (terbuka) 30 else 2, overflow = TextOverflow.Ellipsis
            )
        }
    }
}
