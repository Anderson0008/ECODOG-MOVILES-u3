package com.universidadsanmateo.ecorecolecta

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var nav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si no hay sesión iniciada, vuelve al login
        val prefs = getSharedPreferences("EcoPrefs", MODE_PRIVATE)
        if (!prefs.getBoolean("sesion", false)) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        setContentView(R.layout.activity_main)

        nav = findViewById(R.id.bottomNav)

        nav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_inicio -> mostrar(InicioFragment())
                R.id.nav_catalogo -> mostrar(CatalogoFragment())
                R.id.nav_carrito -> mostrar(CarritoFragment())
                R.id.nav_pagos -> mostrar(PagosFragment())
                R.id.nav_info -> mostrar(InfoFragment())
            }
            true
        }

        // Burbuja con la cantidad de productos en el carrito
        CartManager.onChange = {
            val badge = nav.getOrCreateBadge(R.id.nav_carrito)
            badge.isVisible = CartManager.count() > 0
            badge.number = CartManager.count()
        }

        if (savedInstanceState == null) nav.selectedItemId = R.id.nav_inicio
    }

    fun ir(destino: Int) {
        nav.selectedItemId = destino
    }

    private fun mostrar(f: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.contenedor, f)
            .commit()
    }
}
