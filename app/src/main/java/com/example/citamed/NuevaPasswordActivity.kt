package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.Security.Password
import com.example.citamed.repository.PasswordResetRepository
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch

/**
 * Paso 3 de la recuperación: contraseña nueva.
 * Las mismas reglas que en RegistroActivity.
 */
class NuevaPasswordActivity : AppCompatActivity() {

    private lateinit var repository: PasswordResetRepository

    private lateinit var etPassword: TextInputEditText
    private lateinit var etRepetirPassword: TextInputEditText
    private lateinit var tilPassword: TextInputLayout
    private lateinit var tilRepetirPassword: TextInputLayout
    private lateinit var btnGuardar: Button

    private var correo = ""
    private var codigo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_nueva_password)

        val db = CitaMedDatabase.getInstance(this)
        repository = PasswordResetRepository(db.usuarioDao(), db.passwordResetCodeDao())

        correo = intent.getStringExtra("USER_EMAIL") ?: ""
        codigo = intent.getStringExtra("CODIGO") ?: ""

        etPassword = findViewById(R.id.etPassword)
        etRepetirPassword = findViewById(R.id.etRepetirPassword)
        tilPassword = findViewById(R.id.tilPassword)
        tilRepetirPassword = findViewById(R.id.tilRepetirPassword)
        btnGuardar = findViewById(R.id.btnGuardar)

        configurarValidacionEnVivo()

        btnGuardar.setOnClickListener {
            if (validarFormulario()) guardar()
        }
    }

    private fun guardar() {
        btnGuardar.isEnabled = false
        btnGuardar.text = "Guardando..."

        lifecycleScope.launch {
            val hash = Password.hashear(etPassword.text.toString())
            val resultado = repository.cambiarPassword(correo, codigo, hash)

            resultado.onSuccess {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Su contraseña fue cambiada. Ya puede iniciar sesión.",
                    Snackbar.LENGTH_LONG
                )
                    .setBackgroundTint(getColor(R.color.verde_confirmacion))
                    .setTextColor(getColor(R.color.blanco))
                    .addCallback(object : Snackbar.Callback() {
                        override fun onDismissed(snackbar: Snackbar, event: Int) {
                            irAlLogin()
                        }
                    })
                    .show()
            }.onFailure { error ->
                btnGuardar.isEnabled = true
                btnGuardar.text = "Guardar contraseña"
                Snackbar.make(
                    findViewById(android.R.id.content),
                    error.message ?: "No pudimos cambiar su contraseña",
                    Snackbar.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun irAlLogin() {
        val i = Intent(this, PageLogin::class.java)
        i.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(i)
        finish()
    }

    // ── Validaciones: mismas reglas que RegistroActivity ──

    private fun configurarValidacionEnVivo() {
        etPassword.setOnFocusChangeListener { _, f -> if (!f) validarPassword() }
        etRepetirPassword.setOnFocusChangeListener { _, f -> if (!f) validarRepetirPassword() }

        etPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                etPassword.error = null
                tilPassword.error = null
            }
        })

        etRepetirPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                etRepetirPassword.error = null
                tilRepetirPassword.error = null
            }
        })
    }

    private fun validarPassword(): Boolean {
        val password = etPassword.text.toString()
        if (password.isEmpty()) {
            etPassword.error = "La contraseña es obligatoria"
            return false
        }
        val cumpleTodo = password.length >= 8 &&
                password.any { it.isUpperCase() } &&
                password.any { it.isLowerCase() } &&
                password.any { it.isDigit() } &&
                password.any { it in "!@#\$%^&*()_+-=[]{}|;':\",./<>?" }
        if (!cumpleTodo) {
            etPassword.error = "Debe cumplir con estándares de seguridad:\n" +
                    "• Mínimo 8 caracteres\n" +
                    "• Al menos una mayúscula\n" +
                    "• Al menos una minúscula\n" +
                    "• Al menos un número\n" +
                    "• Al menos un carácter especial (!@#\$%...)"
            return false
        }
        return true
    }

    private fun validarRepetirPassword(): Boolean {
        val password = etPassword.text.toString()
        val repetir = etRepetirPassword.text.toString()
        if (repetir.isEmpty()) {
            etRepetirPassword.error = "Repita su contraseña"
            return false
        }
        if (password != repetir) {
            tilRepetirPassword.error = "Las contraseñas no coinciden"
            return false
        }
        tilRepetirPassword.error = null
        return true
    }

    private fun validarFormulario(): Boolean {
        if (!validarPassword()) { etPassword.requestFocus(); return false }
        if (!validarRepetirPassword()) { etRepetirPassword.requestFocus(); return false }
        return true
    }
}