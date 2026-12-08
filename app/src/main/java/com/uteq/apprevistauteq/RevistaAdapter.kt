package com.uteq.apprevistauteq

import android.content.Intent
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class RevistaAdapter(private val datos: List<Revista>) :
    RecyclerView.Adapter<RevistaAdapter.Holder>() {

    class Holder(p: android.view.View) : RecyclerView.ViewHolder(p) {
        val titulo: TextView = p.findViewById(R.id.titulo)
        val sigla: TextView = p.findViewById(R.id.sigla)
        val descripcion: TextView = p.findViewById(R.id.descripcion)
        val portada: ImageView = p.findViewById(R.id.portada)
    }

    override fun onCreateViewHolder(p: ViewGroup, t: Int): Holder = Holder(
        LayoutInflater.from(p.context).inflate(R.layout.item_revista, p, false)
    )

    override fun getItemCount() = datos.size

    override fun onBindViewHolder(h: Holder, pos: Int) {
        val x = datos[pos]
        h.titulo.text = x.nombre
        h.sigla.text = x.sigla.uppercase()
        h.descripcion.text = HtmlCompat.fromHtml(
            x.descripcion, HtmlCompat.FROM_HTML_MODE_LEGACY
        ).toString().trim()

        val fondo = ColorDrawable(
            ContextCompat.getColor(h.portada.context, R.color.uteq_green_pale)
        )
        Glide.with(h.portada).load(x.portada)
            .placeholder(fondo)
            .error(fondo)
            .fitCenter()
            .into(h.portada)

        h.itemView.setOnClickListener {
            Preferencias.guardarRevista(
                it.context as androidx.appcompat.app.AppCompatActivity,
                x.id,
                x.nombre
            )
            val i = Intent(it.context, IssuesActivity::class.java)
            i.putExtra("journal_id", x.id)
            i.putExtra("titulo", x.nombre)
            it.context.startActivity(i)
        }
    }
}
