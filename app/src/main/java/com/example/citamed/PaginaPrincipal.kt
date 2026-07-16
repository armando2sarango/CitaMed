package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

class PaginaPrincipal : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pagina_principal)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.lyt_login)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val nombre = intent.getStringExtra("USER_NOMBRE")
        val apellido = intent.getStringExtra("USER_APELLIDO")
        val userEmail = intent.getStringExtra("USER_EMAIL")
        val nombreCompleto = listOfNotNull(nombre, apellido)
            .joinToString(" ")
            .ifBlank { "Usuario" }
        findViewById<TextView>(R.id.tvNombre).text = nombreCompleto

        val fabHome = findViewById<FloatingActionButton>(R.id.fab_home)
        fabHome.setOnClickListener {
        }

        // ── BOTÓN AGENDAR CITA ──
        findViewById<Button>(R.id.btnAgendar).setOnClickListener {
            val intentNext = Intent(this, SeleccionEspecialidadActivity::class.java)
            // Pasar los datos del usuario para el flujo de la cita
            val currentUserId = intent.getStringExtra("USER_ID")
            intentNext.putExtra("USER_ID", currentUserId)
            intentNext.putExtra("USER_NOMBRE", nombre)
            intentNext.putExtra("USER_APELLIDO", apellido)
            intentNext.putExtra("USER_EMAIL", userEmail)
            startActivity(intentNext)
        }

        // ── MENÚ DE 3 PUNTOS (arriba a la derecha) ──
        findViewById<ImageView>(R.id.btnMenuOpciones).setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menuInflater.inflate(R.menu.menu_opciones, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.opc_citas -> {
                        val i = Intent(this, MisCitasActivity::class.java)
                        i.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
                        i.putExtra("USER_NOMBRE", nombre)
                        i.putExtra("USER_APELLIDO", apellido)
                        i.putExtra("USER_EMAIL", userEmail)
                        startActivity(i)
                        true
                    }
                    R.id.opc_historial -> {
                        val i = Intent(this, HistorialActivity::class.java)
                        i.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
                        i.putExtra("USER_NOMBRE", nombre)
                        i.putExtra("USER_APELLIDO", apellido)
                        i.putExtra("USER_EMAIL", userEmail)
                        startActivity(i)
                        true
                    }
                    R.id.opc_perfil -> {
                        val i = Intent(this, ProfileActivity::class.java)
                        i.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
                        i.putExtra("USER_EMAIL", userEmail)
                        i.putExtra("USER_NOMBRE", nombre)
                        i.putExtra("USER_APELLIDO", apellido)
                        startActivity(i)
                        true
                    }
                    R.id.opc_cerrar -> {
                        SesionManager.cerrar(this)
                        val i = Intent(this, PageLogin::class.java)
                        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(i)
                        finish()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        // Acciones del menu
        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener {
            val intentNext = Intent(this, MisCitasActivity::class.java)
            intentNext.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
            intentNext.putExtra("USER_NOMBRE", nombre)
            intentNext.putExtra("USER_APELLIDO", apellido)
            intentNext.putExtra("USER_EMAIL", userEmail)
            startActivity(intentNext)
        }
        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
            val intentNext = Intent(this, HistorialActivity::class.java)
            intentNext.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
            intentNext.putExtra("USER_NOMBRE", nombre)
            intentNext.putExtra("USER_APELLIDO", apellido)
            intentNext.putExtra("USER_EMAIL", userEmail)
            startActivity(intentNext)
        }
        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
            val intentNext = Intent(this, ProfileActivity::class.java)
            intentNext.putExtra("USER_ID", intent.getStringExtra("USER_ID"))
            intentNext.putExtra("USER_EMAIL", userEmail)
            intentNext.putExtra("USER_NOMBRE", nombre)
            intentNext.putExtra("USER_APELLIDO", apellido)
            startActivity(intentNext)
        }
        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            SesionManager.cerrar(this)
            val i = Intent(this, PageLogin::class.java)
            i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(i)
            finish()
        }
    }
}