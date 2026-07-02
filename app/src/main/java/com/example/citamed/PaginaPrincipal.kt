package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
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

        val email = intent.getStringExtra("USER_EMAIL")
        findViewById<TextView>(R.id.tvNombre).text = email ?: "Usuario"

        val fabHome = findViewById<FloatingActionButton>(R.id.fab_home)
        fabHome.setOnClickListener {
            // Acción para el botón Home (ya estamos aquí)
        }

        // Listeners para el menú manual
        findViewById<LinearLayout>(R.id.btn_menu_pending).setOnClickListener {
            // Acción Pendientes
        }
        findViewById<LinearLayout>(R.id.btn_menu_history).setOnClickListener {
            // Acción Recientes
        }
        findViewById<LinearLayout>(R.id.btn_menu_profile).setOnClickListener {
            // Acción Perfil
        }
        findViewById<LinearLayout>(R.id.btn_menu_logout).setOnClickListener {
            val intent = Intent(this, PageLogin::class.java)
            startActivity(intent)
            finish()
        }
    }
}