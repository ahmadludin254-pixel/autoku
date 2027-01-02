package com.autoku.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF0B0E14)
private val PANEL = Color(0xFF121722)
private val GARIS = Color(0xFF1F2227)
private val TEKS = Color(0xFFF3F4F6)
private val REDUP = Color(0xFF9CA3AF)
private val HIJAU = Color(0xFF10B981)
private val HIJAU_GELAP = Color(0xFF123A32)
private val GELAP = Color(0xFF04140E)

private fun Modifier.panel(r: Shape, garis: Color = GARIS): Modifier =
    this.clip(r).background(PANEL).border(1.dp, garis, r)

class MainActivity : ComponentActivity() {
    private val versi = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Pelari.sinkronAwal(this)
        if (ScriptStore.daftar(this).isEmpty()) {
            ScriptStore.simpan(this, null, CONTOH)
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = HIJAU)) {
                Layar(versi)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        versi.intValue = versi.intValue + 1
    }
}

@Composable
fun LayarLama(versi: MutableIntState) {
    val c = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var filter by remember { mutableIntStateOf(0) }
    var tick by remember { mutableIntStateOf(0) }
    val semua = remember(versi.intValue, tick) { ScriptStore.daftar(c) }
    val akses = remember(versi.intValue, tick) { AutoService.instance != null }
    val bubble = remember(versi.intValue, tick) { Status.bubbleAktif }

    Column(Modifier.fillMaxSize().background(BG)) {
        Box(Modifier.weight(1f)) {
            if (tab == 0) {
                TabScript(semua, akses, bubble, filter, { filter = it }) { tick += 1 }
            } else {
                val nama = listOf("", "Log Aktivitas", "Statistik", "Pengaturan")[tab]
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(nama + " belum tersedia", color = REDUP, fontSize = 15.sp)
                }
            }
        }
        NavBawah(tab) { tab = it }
    }
}

@Composable
fun TabScript(
    semua: List<SkripData>,
    akses: Boolean,
    bubble: Boolean,
    filter: Int,
    setFilter: (Int) -> Unit,
    ubah: () -> Unit
) {
    val c = LocalContext.current
    val nAktif = semua.count { it.aktif }
    val tampil = when (filter) {
        1 -> semua.filter { it.aktif }
        2 -> semua.filter { !it.aktif }
        else -> semua
    }
    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { Kepala(semua.size, nAktif) }
            item { Statistik(nAktif, akses, bubble) }
            item { Segmen(filter, semua.size, nAktif, setFilter) }
            item { BarisChip(ubah) }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Daftar Script", color = TEKS, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    Text("(" + tampil.size + ")", color = REDUP, fontSize = 16.sp)
                }
            }
            items(tampil, key = { it.id }) { s -> KartuScript(s, ubah) }
            item { TambahBaru() }
        }
        Row(
            Modifier.align(Alignment.BottomEnd).padding(20.dp).height(56.dp)
                .clip(RoundedCornerShape(28.dp)).background(HIJAU)
                .clickable { c.startActivity(Intent(c, EditorActivity::class.java)) }
                .padding(horizontal = 22.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Add, null, tint = GELAP)
            Spacer(Modifier.width(8.dp))
            Text("Script baru", color = GELAP, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun Kepala(total: Int, aktif: Int) {
    val c = LocalContext.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("AUTOMATION HUB", color = REDUP, fontSize = 12.sp, letterSpacing = 3.sp)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Plutus", color = TEKS, fontSize = 32.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(8.dp))
                Box(Modifier.size(10.dp).clip(CircleShape).background(HIJAU))
            }
            Text(total.toString() + " script terpasang · " + aktif + " aktif", color = REDUP, fontSize = 14.sp)
        }
        TombolIkon(Icons.Default.Notifications, "Notifikasi") {
            Toast.makeText(c, "Segera hadir", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.width(8.dp))
        TombolIkon(Icons.Default.Search, "Cari") {
            Toast.makeText(c, "Segera hadir", Toast.LENGTH_SHORT).show()
        }
        Spacer(Modifier.width(8.dp))
        TombolIkon(Icons.Default.Settings, "Pengaturan aksesibilitas") {
            c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
    }
}

@Composable
fun TombolIkon(ikon: ImageVector, desk: String, aksi: () -> Unit) {
    val r = RoundedCornerShape(14.dp)
    Box(Modifier.size(44.dp).panel(r).clickable(onClick = aksi), contentAlignment = Alignment.Center) {
        Icon(ikon, desk, tint = TEKS)
    }
}

@Composable
fun Statistik(nAktif: Int, akses: Boolean, bubble: Boolean) {
    Row(Modifier.fillMaxWidth().panel(RoundedCornerShape(20.dp)).padding(vertical = 18.dp)) {
        Sel(nAktif.toString(), "Script aktif", TEKS, Modifier.weight(1f))
        Sel(if (akses) "Aktif" else "Mati", "Aksesibilitas", if (akses) HIJAU else REDUP, Modifier.weight(1f))
        Sel(if (bubble) "Aktif" else "Mati", "Bubble", if (bubble) HIJAU else REDUP, Modifier.weight(1f))
    }
}

@Composable
fun Sel(nilai: String, label: String, warna: Color, m: Modifier) {
    Column(m, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(nilai, color = warna, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(label, color = REDUP, fontSize = 13.sp)
    }
}

@Composable
fun Segmen(filter: Int, n: Int, nAktif: Int, set: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().panel(RoundedCornerShape(16.dp)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Seg("Semua (" + n + ")", filter == 0, Modifier.weight(1f)) { set(0) }
        Seg("Aktif (" + nAktif + ")", filter == 1, Modifier.weight(1f)) { set(1) }
        Seg("Nonaktif (" + (n - nAktif) + ")", filter == 2, Modifier.weight(1f)) { set(2) }
    }
}

@Composable
fun Seg(teks: String, pilih: Boolean, m: Modifier, aksi: () -> Unit) {
    Box(
        m.height(44.dp).clip(RoundedCornerShape(12.dp))
            .background(if (pilih) HIJAU else Color.Transparent)
            .clickable(onClick = aksi),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (pilih) {
                Icon(Icons.Default.Check, null, tint = GELAP, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
            }
            Text(teks, color = if (pilih) GELAP else REDUP, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BarisChip(ubah: () -> Unit) {
    val c = LocalContext.current
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        ChipKecil("Bubble") {
            if (!Settings.canDrawOverlays(c)) {
                Toast.makeText(c, "Izinkan tampil di atas aplikasi lain, lalu kembali", Toast.LENGTH_LONG).show()
                c.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + c.packageName)))
            } else {
                c.startService(Intent(c, BubbleService::class.java))
                Handler(Looper.getMainLooper()).postDelayed({ ubah() }, 500)
            }
        }
        ChipKecil("Matikan") {
            c.stopService(Intent(c, BubbleService::class.java))
            Handler(Looper.getMainLooper()).postDelayed({ ubah() }, 500)
        }
        ChipKecil("Akses") { c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        ChipKecil("Browser") { c.startActivity(Intent(c, BrowserActivity::class.java)) }
    }
}

@Composable
fun ChipKecil(teks: String, aksi: () -> Unit) {
    Box(
        Modifier.height(44.dp).panel(RoundedCornerShape(22.dp)).clickable(onClick = aksi).padding(horizontal = 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(teks, color = TEKS, fontSize = 15.sp)
    }
}

@Composable
fun Label(teks: String, warna: Color, isi: Color) {
    Text(
        teks, color = warna, fontSize = 12.sp,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(isi).padding(horizontal = 8.dp, vertical = 3.dp)
    )
}

@Composable
fun AksiKecil(ikon: ImageVector, teks: String, aksi: () -> Unit) {
    Row(
        Modifier.clip(RoundedCornerShape(10.dp)).clickable(onClick = aksi).padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(ikon, null, tint = REDUP, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(teks, color = TEKS, fontSize = 14.sp)
    }
}

@Composable
fun KartuScript(s: SkripData, ubah: () -> Unit) {
    val c = LocalContext.current
    var buka by remember { mutableStateOf(false) }
    val ver = Regex("@version\\s+(\\S+)").find(s.kode)?.groupValues?.get(1) ?: "-"
    val mode = Regex("@match\\s+(web|app):").find(s.kode)?.groupValues?.get(1) ?: "app"
    val target = Regex("@match\\s+(?:web|app):(\\S+)").find(s.kode)?.groupValues?.get(1) ?: "-"
    val penulis = Regex("@author\\s+(.+)").find(s.kode)?.groupValues?.get(1)?.trim() ?: "-"
    val r = RoundedCornerShape(20.dp)
    Column(
        Modifier.fillMaxWidth().panel(r, if (s.aktif) HIJAU.copy(alpha = 0.5f) else GARIS).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(56.dp).clip(RoundedCornerShape(16.dp)).background(HIJAU), contentAlignment = Alignment.Center) {
                Text(s.nama.take(2).uppercase(), color = GELAP, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(s.nama, color = TEKS, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("v" + ver, color = REDUP, fontSize = 13.sp)
                    Label(if (mode == "app") "Aplikasi" else "Web", REDUP, Color(0xFF1B262A))
                }
                if (s.aktif) {
                    Label("● Aktif", HIJAU, HIJAU_GELAP)
                } else {
                    Label("● Nonaktif", REDUP, Color(0xFF1B262A))
                }
            }
            Switch(
                checked = s.aktif,
                onCheckedChange = {
                    Pelari.setAktif(c, s.id, it)
                    ubah()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = HIJAU,
                    uncheckedThumbColor = REDUP,
                    uncheckedTrackColor = Color(0xFF263238),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Mode: " + (if (mode == "app") "Aplikasi" else "Web"), color = REDUP, fontSize = 13.sp)
            Text("Target: " + target, color = REDUP, fontSize = 13.sp)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(GARIS))
        Row(verticalAlignment = Alignment.CenterVertically) {
            AksiKecil(Icons.Default.Settings, "Pengaturan") {
                c.startActivity(Intent(c, EditorActivity::class.java).putExtra("id", s.id))
            }
            Spacer(Modifier.width(8.dp))
            AksiKecil(Icons.Default.Info, "Log") {
                Toast.makeText(c, "Log aktivitas belum tersedia", Toast.LENGTH_SHORT).show()
            }
            Spacer(Modifier.weight(1f))
            Icon(
                if (buka) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                "Detail", tint = REDUP,
                modifier = Modifier.clip(CircleShape).clickable { buka = !buka }.padding(6.dp).size(24.dp)
            )
        }
        if (buka) {
            Text("Penulis: " + penulis, color = REDUP, fontSize = 13.sp)
            Text(s.kode.lines().size.toString() + " baris kode", color = REDUP, fontSize = 13.sp)
        }
    }
}

@Composable
fun TambahBaru() {
    val c = LocalContext.current
    Row(
        Modifier.fillMaxWidth()
            .clickable { c.startActivity(Intent(c, EditorActivity::class.java)) }
            .drawBehind {
                drawRoundRect(
                    color = Color(0xFF2E3C41),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)))
                )
            }
            .padding(18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF162126)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Add, null, tint = REDUP)
        }
        Spacer(Modifier.width(14.dp))
        Column {
            Text("Tambah Script Baru", color = TEKS, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text("Impor script atau buat otomatisasi baru", color = REDUP, fontSize = 13.sp)
        }
    }
}

@Composable
fun NavBawahLama(tab: Int, pilih: (Int) -> Unit) {
    val nama = listOf("Script", "Log Aktivitas", "Statistik", "Pengaturan")
    val ikon = listOf(Icons.Default.Menu, Icons.Default.Info, Icons.Default.Star, Icons.Default.Settings)
    Column(Modifier.fillMaxWidth().background(BG)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(GARIS))
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            for (i in 0..3) {
                Column(
                    Modifier.weight(1f).clickable { pilih(i) }.padding(vertical = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(ikon[i], nama[i], tint = if (i == tab) HIJAU else REDUP)
                    Text(nama[i], color = if (i == tab) HIJAU else REDUP, fontSize = 12.sp)
                }
            }
        }
    }
}
