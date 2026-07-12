package com.example.citamed

import android.content.Intent
import android.os.Bundle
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
        val nombreCompleto = listOfNotNull(nombre, apellido)
            .joinToString(" ")
            .ifBlank { "Usuario" }
        findViewById<TextView>(R.id.tvNombre).text = nombreCompleto

        val fabHome = findViewById<FloatingActionButton>(R.id.fab_home)
        fabHome.setOnClickListener {
        }

        // ── MENÚ DE 3 PUNTOS (arriba a la derecha) ──
        findViewById<ImageView>(R.id.btnMenuOpciones).setOnClickListener { v ->
            val popup = PopupMenu(this, v)
            popup.menuInflater.inflate(R.menu.menu_opciones, popup.menu)

            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.opc_citas -> {
                        // abrir Mis citas
                        true
                    }
                    R.id.opc_historial -> {
                        // abrir Historial
                        true
                    }
                    R.id.opc_perfil -> {
                        // abrir Perfil
                        true
                    }
                    R.id.opc_cerrar -> {
                        val intent = Intent(this, PageLogin::class.java)
                        startActivity(intent)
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
        }
        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
        }
        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
        }
        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            val intent = Intent(this, PageLogin::class.java)
            startActivity(intent)
            finish()
        }
    }
}