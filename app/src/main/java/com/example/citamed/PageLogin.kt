package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar

class PageLogin : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_page_login)

        val mail = findViewById<EditText>(R.id.txt_mailLogin)
        val password = findViewById<EditText>(R.id.txt_pswLogin)
        val login = findViewById<Button>(R.id.bt_Login)
        val registro = findViewById<TextView>(R.id.txt_cuenta)

        login.setOnClickListener {
            val correo = mail.text.toString().trim()
            val clave = password.text.toString().trim()

            if (correo.isEmpty() || clave.isEmpty()) {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Complete todos los campos",
                    Snackbar.LENGTH_SHORT
                ).setBackgroundTint(getColor(R.color.azul_marca))
                    .setTextColor(getColor(R.color.blanco))
                    .show()
                return@setOnClickListener
            }

            if (correo == "admin@citamed.com" && clave == "12345") {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "¡Bienvenido a CitaMed!",
                    Snackbar.LENGTH_LONG
                ).setBackgroundTint(getColor(R.color.verde_confirmacion))
                    .setTextColor(getColor(R.color.blanco))
                    .addCallback(object : Snackbar.Callback() {
                        override fun onDismissed(snackbar: Snackbar, event: Int) {
                            val intent = Intent(this@PageLogin, PaginaPrincipal::class.java)
                            intent.putExtra("USER_EMAIL", correo)
                            startActivity(intent)
                            finish()
                        }
                    })
                    .show()
            } else {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Usuario o contraseña incorrectos",
                    Snackbar.LENGTH_LONG
                ).setBackgroundTint(getColor(R.color.azul_noche))
                    .setTextColor(getColor(R.color.blanco))
                    .show()
            }
        }

        registro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }
}