package com.universidadsanmateo.ecorecolecta

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("EcoPrefs", Context.MODE_PRIVATE)

        // Si ya había una sesión iniciada, entra directo a la app
        if (prefs.getBoolean("sesion", false)) {
            irAInicio()
            return
        }

        setContentView(R.layout.activity_login)

        val tilCorreo = findViewById<TextInputLayout>(R.id.tilCorreo)
        val tilClave = findViewById<TextInputLayout>(R.id.tilClave)
        val etCorreo = findViewById<TextInputEditText>(R.id.etCorreo)
        val etClave = findViewById<TextInputEditText>(R.id.etClave)

        // Valida los campos; devuelve true si están bien
        fun validar(): Boolean {
            val correo = etCorreo.text.toString().trim()
            val clave = etClave.text.toString()
            tilCorreo.error = null
            tilClave.error = null
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                tilCorreo.error = "Escribe un correo válido"
                return false
            }
            if (clave.length < 6) {
                tilClave.error = "Mínimo 6 caracteres"
                return false
            }
            return true
        }

        findViewById<Button>(R.id.btnRegistro).setOnClickListener {
            if (!validar()) return@setOnClickListener
            prefs.edit()
                .putString("correo", etCorreo.text.toString().trim())
                .putString("clave", etClave.text.toString())
                .apply()
            Toast.makeText(this, "Cuenta creada. Ya puedes ingresar.", Toast.LENGTH_SHORT).show()
        }

        findViewById<Button>(R.id.btnIngresar).setOnClickListener {
            if (!validar()) return@setOnClickListener
            val correoGuardado = prefs.getString("correo", null)
            val claveGuardada = prefs.getString("clave", null)

            if (correoGuardado == null) {
                Toast.makeText(this, "Primero crea una cuenta", Toast.LENGTH_SHORT).show()
            } else if (etCorreo.text.toString().trim() == correoGuardado &&
                etClave.text.toString() == claveGuardada
            ) {
                prefs.edit().putBoolean("sesion", true).apply()
                irAInicio()
            } else {
                tilClave.error = "Correo o contraseña incorrectos"
            }
        }
    }

    private fun irAInicio() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
