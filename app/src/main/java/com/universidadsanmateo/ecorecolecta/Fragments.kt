package com.universidadsanmateo.ecorecolecta

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.snackbar.Snackbar

class InicioFragment : Fragment(R.layout.fragment_inicio) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<Button>(R.id.btnVerCatalogo).setOnClickListener {
            (activity as MainActivity).ir(R.id.nav_catalogo)
        }
        view.findViewById<Button>(R.id.btnSolicitar).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Solicitud enviada")
                .setMessage("Un asesor de ECODOG te contactará para programar la recolección.")
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }
}

class CatalogoFragment : Fragment(R.layout.fragment_catalogo) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val rv = view.findViewById<RecyclerView>(R.id.rvCatalogo)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = ProductAdapter(Catalogo.productos.map { it to 0 }, "Agregar") { p ->
            CartManager.add(p)
            Snackbar.make(view, "${p.nombre} agregado al carrito", Snackbar.LENGTH_SHORT).show()
        }
    }
}

class CarritoFragment : Fragment(R.layout.fragment_carrito) {
    private lateinit var adapter: ProductAdapter
    private lateinit var tvTotal: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        tvTotal = view.findViewById(R.id.tvTotal)
        adapter = ProductAdapter(CartManager.list(), "Quitar") { p ->
            CartManager.remove(p)
            refrescar()
        }
        val rv = view.findViewById<RecyclerView>(R.id.rvCarrito)
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        view.findViewById<Button>(R.id.btnPagar).setOnClickListener {
            if (CartManager.count() == 0) {
                Toast.makeText(requireContext(), "Tu carrito está vacío", Toast.LENGTH_SHORT).show()
            } else {
                (activity as MainActivity).ir(R.id.nav_pagos)
            }
        }
        view.findViewById<Button>(R.id.btnVaciar).setOnClickListener {
            CartManager.clear()
            refrescar()
        }
        refrescar()
    }

    private fun refrescar() {
        adapter.update(CartManager.list())
        tvTotal.text = "Total: ${CartManager.total().cop()}"
    }
}

class PagosFragment : Fragment(R.layout.fragment_pagos) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.findViewById<TextView>(R.id.tvResumen).text =
            "Total a pagar: ${CartManager.total().cop()}"

        view.findViewById<Button>(R.id.btnConfirmar).setOnClickListener {
            if (CartManager.count() == 0) {
                Toast.makeText(requireContext(), "Agrega productos al carrito primero", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val rg = view.findViewById<RadioGroup>(R.id.rgMetodos)
            val metodo = view.findViewById<RadioButton>(rg.checkedRadioButtonId).text
            val total = CartManager.total().cop()

            AlertDialog.Builder(requireContext())
                .setTitle("¡Pedido confirmado!")
                .setMessage("Pagaste $total con $metodo. Gracias por cuidar el planeta.")
                .setPositiveButton("Aceptar") { _, _ ->
                    CartManager.clear()
                    (activity as MainActivity).ir(R.id.nav_inicio)
                }
                .show()
        }
    }
}

class InfoFragment : Fragment(R.layout.fragment_info) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val enlaces = mapOf(
            R.id.btnFacebook to "https://www.facebook.com/ecorecolecta",
            R.id.btnInstagram to "https://www.instagram.com/ecorecolecta",
            R.id.btnWhatsapp to "https://wa.me/5730000000",
            R.id.btnWeb to "https://www.ecorecolecta.com"
        )
        view.findViewById<Button>(R.id.btnSalir).setOnClickListener {
            requireContext().getSharedPreferences("EcoPrefs", Context.MODE_PRIVATE)
                .edit().putBoolean("sesion", false).apply()
            CartManager.clear()
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }

        view.findViewById<ComposeView>(R.id.composeWeb).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent { AccionesWeb() }
        }

        enlaces.forEach { (id, url) ->
            view.findViewById<Button>(id).setOnClickListener {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            }
        }
    }
}
