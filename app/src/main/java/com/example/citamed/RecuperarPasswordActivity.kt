package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.repository.PasswordResetRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class RecuperarPasswordActivity : AppCompatActivity() {

    private lateinit var repository: PasswordResetRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_recuperar_password)

        val db = CitaMedDatabase.getInstance(this)
        repository = PasswordResetRepository(db.usuarioDao(), db.passwordResetCodeDao())

        val mail = findViewById<EditText>(R.id.txt_mailRecuperar)
        val enviar = findViewById<Button>(R.id.bt_enviarCodigo)
        val volver = findViewById<TextView>(R.id.txt_volverLogin)

        enviar.setOnClickListener {
            val correo = mail.text.toString().trim()

            if (correo.isEmpty()) {
                mostrarMensaje("Ingresa tu correo", R.color.azul_marca)
                return@setOnClickListener
            }

            enviar.isEnabled = false

            lifecycleScope.launch {
                val resultado = repository.solicitarCodigo(correo)
                enviar.isEnabled = true

                resultado.onSuccess {
                    mostrarMensaje("Código enviado, revisa tu correo", R.color.verde_confirmacion)
                    val intent = Intent(this@RecuperarPasswordActivity, VerificarCodigoActivity::class.java)
                    intent.putExtra("USER_EMAIL", correo)
                    startActivity(intent)
                }.onFailure { error ->
                    mostrarMensaje(error.message ?: "Error al enviar el código", R.color.azul_noche)
                }
            }
        }

        volver.setOnClickListener { finish() }
    }

    private fun mostrarMensaje(texto: String, colorFondo: Int) {
        Snackbar.make(findViewById(android.R.id.content), texto, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(colorFondo))
            .setTextColor(getColor(R.color.blanco))
            .show()
    }
}