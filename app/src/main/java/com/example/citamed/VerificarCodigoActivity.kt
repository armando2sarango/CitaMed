package com.example.citamed

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.Security.Password
import com.example.citamed.repository.PasswordResetRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

class VerificarCodigoActivity : AppCompatActivity() {

    private lateinit var repository: PasswordResetRepository
    private lateinit var email: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verificar_codigo)

        email = intent.getStringExtra("USER_EMAIL") ?: ""

        val db = CitaMedDatabase.getInstance(this)
        repository = PasswordResetRepository(db.usuarioDao(), db.passwordResetCodeDao())

        val codigo = findViewById<EditText>(R.id.txt_codigo)
        val nuevaPass = findViewById<EditText>(R.id.txt_nuevaPassword)
        val confirmarPass = findViewById<EditText>(R.id.txt_confirmarPassword)
        val confirmar = findViewById<Button>(R.id.bt_confirmarCambio)

        confirmar.setOnClickListener {
            val codigoTexto = codigo.text.toString().trim()
            val pass1 = nuevaPass.text.toString().trim()
            val pass2 = confirmarPass.text.toString().trim()

            if (codigoTexto.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
                mostrarMensaje("Completa todos los campos", R.color.azul_marca)
                return@setOnClickListener
            }

            if (pass1 != pass2) {
                mostrarMensaje("Las contraseñas no coinciden", R.color.azul_noche)
                return@setOnClickListener
            }

            if (pass1.length < 6) {
                mostrarMensaje("La contraseña debe tener al menos 6 caracteres", R.color.azul_noche)
                return@setOnClickListener
            }

            confirmar.isEnabled = false

            lifecycleScope.launch {
                val hashNueva = Password.hashear(pass1) // ajusta al nombre real de tu método
                val resultado = repository.validarCodigoYCambiarPassword(email, codigoTexto, hashNueva)
                confirmar.isEnabled = true

                resultado.onSuccess {
                    mostrarMensaje("Contraseña actualizada correctamente", R.color.verde_confirmacion)
                    finish()
                }.onFailure { error ->
                    mostrarMensaje(error.message ?: "Error al cambiar la contraseña", R.color.azul_noche)
                }
            }
        }
    }

    private fun mostrarMensaje(texto: String, colorFondo: Int) {
        Snackbar.make(findViewById(android.R.id.content), texto, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(colorFondo))
            .setTextColor(getColor(R.color.blanco))
            .show()
    }
}