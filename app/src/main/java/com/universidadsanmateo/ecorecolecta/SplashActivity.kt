package com.universidadsanmateo.ecorecolecta

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val logo = findViewById<View>(R.id.logoContainer)
        val titulo = findViewById<View>(R.id.tvTitulo)
        val lema = findViewById<View>(R.id.tvLema)
        val progreso = findViewById<View>(R.id.progreso)

        // Estado inicial (invisible)
        logo.alpha = 0f
        logo.scaleX = 0.6f
        logo.scaleY = 0.6f
        titulo.alpha = 0f
        titulo.translationY = 40f
        lema.alpha = 0f
        progreso.alpha = 0f

        // 1. El logo aparece con un pequeño rebote
        logo.animate().alpha(1f).scaleX(1f).scaleY(1f)
            .setDuration(700)
            .setInterpolator(OvershootInterpolator())
            .start()

        // 2. El título sube y aparece
        titulo.animate().alpha(1f).translationY(0f)
            .setStartDelay(400).setDuration(600).start()

        // 3. Aparece el lema
        lema.animate().alpha(1f)
            .setStartDelay(800).setDuration(600).start()

        // 4. Aparece la barra de carga
        progreso.animate().alpha(1f)
            .setStartDelay(1000).setDuration(400).start()

        // 5. Después de 2.5 s pasa al login (el login ya redirige a Main si hay sesión)
        handler.postDelayed({
            startActivity(Intent(this, LoginActivity::class.java))
            @Suppress("DEPRECATION")
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }, 2500)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }
}