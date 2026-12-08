package com.uteq.apprevistauteq

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Typeface
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

enum class Pantalla {
    REVISTAS,
    EDICIONES,
    ARTICULOS
}

data class Seleccion(val id: String, val titulo: String)

object Preferencias {
    private const val ARCHIVO = "uteq_revistas"
    private const val REVISTA_ID = "revista_id"
    private const val REVISTA_TITULO = "revista_titulo"
    private const val EDICION_ID = "edicion_id"
    private const val EDICION_TITULO = "edicion_titulo"

    fun guardarRevista(c: AppCompatActivity, id: String, titulo: String) {
        c.getSharedPreferences(ARCHIVO, 0).edit()
            .putString(REVISTA_ID, id)
            .putString(REVISTA_TITULO, titulo)
            .apply()
    }

    fun guardarEdicion(c: AppCompatActivity, id: String, titulo: String) {
        c.getSharedPreferences(ARCHIVO, 0).edit()
            .putString(EDICION_ID, id)
            .putString(EDICION_TITULO, titulo)
            .apply()
    }

    fun revista(c: AppCompatActivity): Seleccion {
        val p = c.getSharedPreferences(ARCHIVO, 0)
        return Seleccion(
            p.getString(REVISTA_ID, "").orEmpty(),
            p.getString(REVISTA_TITULO, "").orEmpty()
        )
    }

    fun edicion(c: AppCompatActivity): Seleccion {
        val p = c.getSharedPreferences(ARCHIVO, 0)
        return Seleccion(
            p.getString(EDICION_ID, "").orEmpty(),
            p.getString(EDICION_TITULO, "").orEmpty()
        )
    }
}

fun AppCompatActivity.configurarLista(
    tipo: Pantalla,
    adaptador: RecyclerView.Adapter<*>,
    volverA: Pantalla? = null,
    textoVolver: String = "Volver",
    recargar: () -> Unit
) {
    WindowCompat.setDecorFitsSystemWindows(window, false)
    setContentView(R.layout.activity_lista)

    val icono = findViewById<ImageView>(R.id.iconoMarca)
    val subtitulo = findViewById<TextView>(R.id.subtituloMarca)
    val seccion = findViewById<TextView>(R.id.seccion)

    when (tipo) {
        Pantalla.REVISTAS -> {
            icono.setImageResource(R.drawable.ic_brand_bookmark)
            subtitulo.text = "Revista"
            seccion.text = "CATÁLOGO DE REVISTAS"
        }
        Pantalla.EDICIONES -> {
            icono.setImageResource(R.drawable.ic_brand_layers)
            subtitulo.text = "Ediciones"
            seccion.text = "EDICIONES PUBLICADAS"
        }
        Pantalla.ARTICULOS -> {
            icono.setImageResource(R.drawable.ic_brand_play)
            subtitulo.text = "Artículos"
            seccion.text = "ARTÍCULOS CIENTÍFICOS"
        }
    }

    findViewById<TextView>(R.id.btnRegresar).apply {
        if (volverA == null) {
            visibility = View.GONE
        } else {
            visibility = View.VISIBLE
            text = textoVolver
            setOnClickListener { navegar(volverA) }
        }
    }

    findViewById<TextView>(R.id.estado).setOnClickListener { recargar() }
    findViewById<RecyclerView>(R.id.lista).apply {
        layoutManager = LinearLayoutManager(this@configurarLista)
        adapter = adaptador
        setHasFixedSize(false)
    }

    configurarNavegacionInferior(tipo)

    findViewById<View>(R.id.raiz).let { raiz ->
        ViewCompat.setOnApplyWindowInsetsListener(raiz) { v, w ->
            val i = w.getInsets(
                WindowInsetsCompat.Type.systemBars() or
                    WindowInsetsCompat.Type.displayCutout()
            )
            v.setPadding(0, i.top, 0, i.bottom)
            w
        }
    }
}

private fun AppCompatActivity.configurarNavegacionInferior(tipo: Pantalla) {
    val verde = ContextCompat.getColor(this, R.color.uteq_green)
    val gris = ContextCompat.getColor(this, R.color.uteq_gray)

    fun pintar(item: View, icono: ImageView, texto: TextView, activo: Boolean) {
        val color = if (activo) verde else gris
        ImageViewCompat.setImageTintList(icono, ColorStateList.valueOf(color))
        texto.setTextColor(color)
        texto.setTypeface(null, if (activo) Typeface.BOLD else Typeface.NORMAL)
        item.isSelected = activo
    }

    val navRevistas = findViewById<View>(R.id.navRevistas)
    val navEdiciones = findViewById<View>(R.id.navEdiciones)
    val navArticulos = findViewById<View>(R.id.navArticulos)

    pintar(
        navRevistas,
        findViewById(R.id.navRevistasIcono),
        findViewById(R.id.navRevistasTexto),
        tipo == Pantalla.REVISTAS
    )
    pintar(
        navEdiciones,
        findViewById(R.id.navEdicionesIcono),
        findViewById(R.id.navEdicionesTexto),
        tipo == Pantalla.EDICIONES
    )
    pintar(
        navArticulos,
        findViewById(R.id.navArticulosIcono),
        findViewById(R.id.navArticulosTexto),
        tipo == Pantalla.ARTICULOS
    )

    navRevistas.setOnClickListener { navegar(Pantalla.REVISTAS) }
    navEdiciones.setOnClickListener { navegar(Pantalla.EDICIONES) }
    navArticulos.setOnClickListener { navegar(Pantalla.ARTICULOS) }
}

private fun AppCompatActivity.navegar(destino: Pantalla) {
    when (destino) {
        Pantalla.REVISTAS -> abrir(RevistasActivity::class.java)
        Pantalla.EDICIONES -> {
            val revista = Preferencias.revista(this)
            if (revista.id.isBlank()) {
                aviso("Primero selecciona una revista del catálogo")
            } else {
                val i = Intent(this, IssuesActivity::class.java)
                i.putExtra("journal_id", revista.id)
                i.putExtra("titulo", revista.titulo)
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(i)
            }
        }
        Pantalla.ARTICULOS -> {
            val edicion = Preferencias.edicion(this)
            if (edicion.id.isBlank()) {
                aviso("Primero selecciona una edición")
            } else {
                val i = Intent(this, PubsActivity::class.java)
                i.putExtra("issue_id", edicion.id)
                i.putExtra("titulo", edicion.titulo)
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                startActivity(i)
            }
        }
    }
}

private fun AppCompatActivity.abrir(clase: Class<*>) {
    val i = Intent(this, clase)
    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
    startActivity(i)
}

private fun AppCompatActivity.aviso(mensaje: String) {
    Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show()
}
