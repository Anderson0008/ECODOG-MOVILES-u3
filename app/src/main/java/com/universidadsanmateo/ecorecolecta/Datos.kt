package com.universidadsanmateo.ecorecolecta

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.NumberFormat
import java.util.Locale

data class Product(val id: Int, val nombre: String, val descripcion: String, val precio: Int)

object Catalogo {
    val productos = listOf(
        Product(1, "Bolsas biodegradables x50", "Resistentes, compostables, 60 L", 18000),
        Product(2, "Caneca de reciclaje 3 en 1", "Papel, plástico y orgánicos", 85000),
        Product(3, "Compostera doméstica", "Convierte tus residuos en abono", 120000),
        Product(4, "Kit guantes y tapabocas", "Para manejo seguro de residuos", 25000),
        Product(5, "Recolección mensual", "4 visitas al mes a tu hogar", 60000),
        Product(6, "Bolsa reutilizable de tela", "Algodón orgánico", 12000)
    )
}

object CartManager {
    private val items = linkedMapOf<Product, Int>()
    var onChange: (() -> Unit)? = null

    fun add(p: Product) {
        items[p] = (items[p] ?: 0) + 1
        onChange?.invoke()
    }

    fun remove(p: Product) {
        val q = (items[p] ?: return) - 1
        if (q <= 0) items.remove(p) else items[p] = q
        onChange?.invoke()
    }

    fun clear() {
        items.clear()
        onChange?.invoke()
    }

    fun list(): List<Pair<Product, Int>> = items.toList()
    fun count(): Int = items.values.sum()
    fun total(): Int = items.entries.sumOf { it.key.precio * it.value }
}

fun Int.cop(): String =
    "$" + NumberFormat.getInstance(Locale("es", "CO")).format(this) + " COP"

class ProductAdapter(
    private var data: List<Pair<Product, Int>>,
    private val etiqueta: String,
    private val onClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val nombre: TextView = v.findViewById(R.id.tvNombre)
        val desc: TextView = v.findViewById(R.id.tvDesc)
        val precio: TextView = v.findViewById(R.id.tvPrecio)
        val cantidad: TextView = v.findViewById(R.id.tvCantidad)
        val boton: Button = v.findViewById(R.id.btnAccion)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) = VH(
        LayoutInflater.from(parent.context).inflate(R.layout.item_product, parent, false)
    )

    override fun getItemCount() = data.size

    override fun onBindViewHolder(h: VH, i: Int) {
        val (p, q) = data[i]
        h.nombre.text = p.nombre
        h.desc.text = p.descripcion
        h.precio.text = p.precio.cop()
        h.cantidad.visibility = if (q > 0) View.VISIBLE else View.GONE
        h.cantidad.text = "x$q"
        h.boton.text = etiqueta
        h.boton.setOnClickListener { onClick(p) }
    }

    fun update(nuevos: List<Pair<Product, Int>>) {
        data = nuevos
        notifyDataSetChanged()
    }
}
