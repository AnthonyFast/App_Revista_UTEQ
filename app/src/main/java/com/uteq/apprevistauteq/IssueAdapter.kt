package com.uteq.apprevistauteq

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class IssueAdapter(private val datos: List<Issue>) :
    RecyclerView.Adapter<IssueAdapter.Holder>() {

    class Holder(p: android.view.View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val meta: TextView = p.findViewById(R.id.meta)
        val fecha: TextView = p.findViewById(R.id.fecha)
        val doi: TextView = p.findViewById(R.id.doi)
        val portada: ImageView = p.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int) = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_issue, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.titulo.ifBlank { "Edición UTEQ" }
        h.meta.text = listOfNotNull(
            x.volumen.takeIf { it.isNotBlank() }?.let { "Vol. $it" },
            x.numero.takeIf { it.isNotBlank() }?.let { "Núm. $it" },
            x.anio.takeIf { it.isNotBlank() }
        ).joinToString(" · ").ifBlank { "Edición institucional" }
        h.fecha.text = Fechas.bonita(x.fecha).ifBlank { "Fecha no disponible" }
        h.doi.text = if (x.doi.isBlank()) "DOI no disponible" else x.doi

        val fondo = ColorDrawable(
            ContextCompat.getColor(h.portada.context, R.color.uteq_green_pale)
        )
        Glide.with(h.portada).load(x.portada)
            .placeholder(fondo)
            .error(fondo)
            .centerCrop()
            .into(h.portada)

        h.itemView.setOnClickListener {
            Preferencias.guardarEdicion(
                it.context as AppCompatActivity,
                x.id,
                x.titulo
            )
            val i = Intent(it.context, PubsActivity::class.java)
            i.putExtra("issue_id", x.id)
            i.putExtra("titulo", x.titulo)
            it.context.startActivity(i)
        }
    }
}
