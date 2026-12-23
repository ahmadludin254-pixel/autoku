package com.autoku.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BG = Color(0xFF12151A)
private val KARTU = Color(0xFF1B2028)
private val GARIS = Color(0xFF2A313C)
private val TEKS = Color(0xFFEEF1F5)
private val REDUP = Color(0xFFA0A9B6)
private val MINT = Color(0xFF3DDC97)
private val GELAP = Color(0xFF0B1A12)
private val MINT_GELAP = Color(0xFF12342A)

class MainActivity : ComponentActivity() {
    private val versi = mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ScriptStore.daftar(this).isEmpty()) {
            ScriptStore.simpan(this, null, CONTOH)
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = MINT)) {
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
fun Layar(versi: MutableIntState) {
    val c = LocalContext.current
    var filter by remember { mutableStateOf(0) }
    var tick by remember { mutableStateOf(0) }
    val semua = remember(versi.intValue, tick) { ScriptStore.daftar(c) }
    val tampil = when (filter) {
        1 -> semua.filter { it.aktif }
        2 -> semua.filter { !it.aktif }
        else -> semua
    }
    val nAktif = semua.count { it.aktif }

    Box(Modifier.fillMaxSize().background(BG)) {
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Text(
                "AutoKu", color = TEKS, fontSize = 28.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 32.dp)
            )
            Text("${semua.size} script terpasang · $nAktif aktif", color = REDUP, fontSize = 14.sp)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pil("Bubble", false) {
                    if (!Settings.canDrawOverlays(c)) {
                        Toast.makeText(c, "Izinkan tampil di atas aplikasi lain, lalu kembali", Toast.LENGTH_LONG).show()
                        c.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + c.packageName)))
                    } else {
                        c.startService(Intent(c, BubbleService::class.java))
                    }
                }
                Pil("Matikan", false) { c.stopService(Intent(c, BubbleService::class.java)) }
                Pil("Akses", false) { c.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                Pil("Browser", false) { c.startActivity(Intent(c, BrowserActivity::class.java)) }
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Pil("Semua", filter == 0) { filter = 0 }
                Pil("Aktif", filter == 1) { filter = 1 }
                Pil("Nonaktif", filter == 2) { filter = 2 }
            }
            Spacer(Modifier.height(16.dp))
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 96.dp)
            ) {
                items(tampil, key = { it.id }) { s -> KartuScript(s) { tick += 1 } }
            }
        }
        Box(
            Modifier.align(Alignment.BottomEnd).padding(20.dp).height(52.dp)
                .clip(RoundedCornerShape(26.dp)).background(MINT)
                .clickable { c.startActivity(Intent(c, EditorActivity::class.java)) }
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("+ Script baru", color = GELAP, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun Pil(teks: String, aktif: Boolean, aksi: () -> Unit) {
    val bentuk = RoundedCornerShape(22.dp)
    Box(
        Modifier.height(44.dp).clip(bentuk)
            .background(if (aktif) MINT else Color.Transparent)
            .border(1.dp, if (aktif) MINT else GARIS, bentuk)
            .clickable(onClick = aksi)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            teks, color = if (aktif) GELAP else TEKS, fontSize = 14.sp,
            fontWeight = if (aktif) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
fun KartuScript(s: SkripData, ubah: () -> Unit) {
    val c = LocalContext.current
    val ver = Regex("@version\\s+(\\S+)").find(s.kode)?.groupValues?.get(1) ?: "-"
    val bentuk = RoundedCornerShape(16.dp)
    Column(
        Modifier.fillMaxWidth().clip(bentuk).background(KARTU).border(1.dp, GARIS, bentuk)
            .clickable {
                c.startActivity(Intent(c, EditorActivity::class.java).putExtra("id", s.id))
            }
            .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(MINT_GELAP),
                contentAlignment = Alignment.Center
            ) {
                Text(s.nama.take(2).uppercase(), color = MINT, fontFamily = FontFamily.Monospace, fontSize = 15.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(s.nama, color = TEKS, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text("v" + ver, color = REDUP, fontSize = 13.sp)
            }
            Switch(
                checked = s.aktif,
                onCheckedChange = {
                    ScriptStore.setAktif(c, s.id, it)
                    ubah()
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = GELAP,
                    checkedTrackColor = MINT,
                    uncheckedThumbColor = REDUP,
                    uncheckedTrackColor = Color(0xFF343C49),
                    uncheckedBorderColor = Color.Transparent
                )
            )
        }
        Text(
            if (s.aktif) "● Aktif" else "● Nonaktif",
            color = if (s.aktif) MINT else REDUP, fontSize = 13.sp
        )
    }
}
