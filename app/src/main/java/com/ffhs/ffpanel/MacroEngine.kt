package com.ffhs.ffpanel

import android.content.Context
import android.os.Handler
import android.os.Looper
import java.util.Random

class MacroEngine(private val context: Context) {

    private val handler = Handler(Looper.getMainLooper())
    private val random = Random()

    private var rapidFireRunnable: Runnable? = null
    private var crouchRunnable: Runnable? = null

    // ⚠️ CALIBRAR: coordenadas do botão de tiro no SEU HUD
    // Exemplo pra 2400x1080 landscape: tiro geralmente perto de (2150, 890)
    private val shootX = 2150
    private val shootY = 890

    // ⚠️ CALIBRAR: botão de agachar (crouch)
    private val crouchX = 200
    private val crouchY = 950

    private fun jitter(base: Long, spread: Long = 18): Long {
        // Jitter aleatório pra não parecer clique robótico (anti-detecção)
        return base + random.nextLong() % spread - spread / 2
    }

    fun startRapidFire() {
        stopRapidFire()
        val runnable = object : Runnable {
            override fun run() {
                execShell("input tap $shootX $shootY")
                handler.postDelayed(this, jitter(60))
            }
        }
        rapidFireRunnable = runnable
        handler.post(runnable)
    }

    fun stopRapidFire() {
        rapidFireRunnable?.let { handler.removeCallbacks(it) }
        rapidFireRunnable = null
    }

    fun startCrouchSpam() {
        stopCrouchSpam()
        val runnable = object : Runnable {
            override fun run() {
                execShell("input tap $crouchX $crouchY")
                handler.postDelayed(this, jitter(120))
            }
        }
        crouchRunnable = runnable
        handler.post(runnable)
    }

    fun stopCrouchSpam() {
        crouchRunnable?.let { handler.removeCallbacks(it) }
        crouchRunnable = null
    }

    fun stopAll() {
        stopRapidFire()
        stopCrouchSpam()
    }

    private fun execShell(cmd: String) {
        // Executa via Shizuku se disponível, senão tenta runtime (vai falhar sem root — normal)
        try {
            val shizuku = Class.forName("rikish.shizuku.Shizuku")
            val bindMethod = shizuku.getMethod("getBinder")
            val binder = bindMethod.invoke(null) as? android.os.IBinder
            if (binder != null) {
                val shellMethod = shizuku.getMethod("newProcess", Array<String>::class.java, String::class.java, String::class.java)
                val process = shellMethod.invoke(null, arrayOf("sh", "-c", cmd), null, null) as? Process
                process?.waitFor()
                return
            }
        } catch (_: Exception) {
            // Shizuku não disponível — cai pro fallback
        }

        try {
            Runtime.getRuntime().exec(arrayOf("sh", "-c", cmd))
        } catch (_: Exception) {
            // Sem root, sem Shizuku — macro silenciosamente não faz nada
        }
    }
}
