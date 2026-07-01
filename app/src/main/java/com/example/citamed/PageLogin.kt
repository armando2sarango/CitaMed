package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.jvm.java


class PageLogin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_page_login)

        val mail = findViewById<EditText>(R.id.txt_mailLogin)
        val password = findViewById<EditText>(R.id.txt_pswLogin)
        val login = findViewById<Button>(R.id.bt_Login)
        val registro = findViewById<TextView>(R.id.txt_cuenta)

        login.setOnClickListener {

            val correo = mail.text.toString().trim()
            val clave = password.text.toString().trim()

            if (correo == "admin@citamed.com" && clave == "12345") {

                val intent = Intent(this, PaginaPrincipal::class.java)
                startActivity(intent)

            } else {

                Toast.makeText(
                    this,
                    "Usuario no registrado. Regístrese.",
                    Toast.LENGTH_LONG
                ).show()

            }

        }

        registro.setOnClickListener {


            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)

        }

    }
}