package com.ffhs.ffpanel

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 64, 32, 64)
        }

        val startBtn = Button(this).apply {
            text = "Iniciar Painel"
            setOnClickListener { startOverlay() }
        }

        val permBtn = Button(this).apply {
            text = "Permitir Sobreposição"
            setOnClickListener { requestOverlayPermission() }
        }

        layout.addView(permBtn)
        layout.addView(startBtn)
        setContentView(layout)
    }

    private fun requestOverlayPermission() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            ))
        } else {
            Toast.makeText(this, "Permissão já concedida ✔", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Conceda a permissão de sobreposição primeiro!", Toast.LENGTH_SHORT).show()
            requestOverlayPermission()
            return
        }

        val svc = Intent(this, OverlayService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(svc)
        } else {
            startService(svc)
        }
        Toast.makeText(this, "Painel iniciado 🎯", Toast.LENGTH_SHORT).show()
    }
}
