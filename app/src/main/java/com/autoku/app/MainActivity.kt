package com.autoku.app

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.gravity = Gravity.CENTER
        root.setBackgroundColor(Color.parseColor("#12151A"))

        val on = Button(this)
        on.text = "Aktifkan bubble"
        on.setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Izinkan tampil di atas aplikasi lain, lalu kembali", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            } else {
                startService(Intent(this, BubbleService::class.java))
            }
        }
        val off = Button(this)
        off.text = "Matikan bubble"
        off.setOnClickListener { stopService(Intent(this, BubbleService::class.java)) }

        root.addView(on)
        root.addView(off)
        val acc = Button(this)
        acc.text = "Aktifkan aksesibilitas"
        acc.setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        root.addView(acc)
        setContentView(root)
    }
}
