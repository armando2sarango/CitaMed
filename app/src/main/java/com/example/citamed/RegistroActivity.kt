package com.example.citamed

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar

class RegistroActivity : AppCompatActivity() {

    private lateinit var etNombre: TextInputEditText
    private lateinit var etCedula: TextInputEditText
    private lateinit var etFechaNacimiento: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etRepetirPassword: TextInputEditText
    private lateinit var tilRepetirPassword: TextInputLayout
    private lateinit var btnRegistrarse: Button
    private lateinit var txtYaTienesCuenta: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        // Inicializar vistas
        etNombre = findViewById(R.id.etNombre)
        etCedula = findViewById(R.id.etCedula)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        etTelefono = findViewById(R.id.etTelefono)
        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etPassword)
        etRepetirPassword = findViewById(R.id.etRepetirPassword)
        tilRepetirPassword = findViewById(R.id.tilRepetirPassword)
        btnRegistrarse = findViewById(R.id.btnRegistrarse)
        txtYaTienesCuenta = findViewById(R.id.txtYaTienesCuenta)

        // DatePicker al tocar fecha de nacimiento
        etFechaNacimiento.setOnClickListener {
            val calendario = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, anio, mes, dia ->
                    val fecha = "%02d/%02d/%d".format(dia, mes + 1, anio)
                    etFechaNacimiento.setText(fecha)
                },
                calendario.get(Calendar.YEAR) - 18, // default: mayor de edad
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).apply {
                // No permitir fechas futuras
                datePicker.maxDate = Calendar.getInstance().timeInMillis
            }.show()
        }

        // Botón registrarse
        btnRegistrarse.setOnClickListener {
            if (validarFormulario()) {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "¡Cuenta creada exitosamente!",
                    Snackbar.LENGTH_LONG
                ).setBackgroundTint(getColor(R.color.verde_confirmacion))
                    .setTextColor(getColor(R.color.blanco))
                    .addCallback(object : Snackbar.Callback() {
                        override fun onDismissed(snackbar: Snackbar, event: Int) {
                            irAlLogin()
                        }
                    })
                    .show()
            }
        }

        // Ya tienes cuenta → Login
        txtYaTienesCuenta.setOnClickListener {
            irAlLogin()
        }
    }

    private fun validarFormulario(): Boolean {

        val nombre = etNombre.text.toString().trim()
        val cedula = etCedula.text.toString().trim()
        val fecha = etFechaNacimiento.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val password = etPassword.text.toString()
        val repetirPassword = etRepetirPassword.text.toString()

        // Nombre: al menos nombre y apellido
        if (nombre.isEmpty()) {
            etNombre.error = "El nombre es obligatorio"
            etNombre.requestFocus()
            return false
        }
        if (nombre.split(" ").filter { it.isNotEmpty() }.size < 2) {
            etNombre.error = "Ingrese nombre y apellido"
            etNombre.requestFocus()
            return false
        }

        // Cédula: exactamente 10 dígitos
        if (cedula.isEmpty()) {
            etCedula.error = "La cédula es obligatoria"
            etCedula.requestFocus()
            return false
        }
        if (cedula.length != 10) {
            etCedula.error = "La cédula debe tener 10 dígitos"
            etCedula.requestFocus()
            return false
        }

        // Fecha de nacimiento
        if (fecha.isEmpty()) {
            etFechaNacimiento.error = "Seleccione su fecha de nacimiento"
            etFechaNacimiento.requestFocus()
            return false
        }

        // Teléfono: mínimo 9 dígitos
        if (telefono.isEmpty()) {
            etTelefono.error = "El teléfono es obligatorio"
            etTelefono.requestFocus()
            return false
        }
        if (telefono.length < 9) {
            etTelefono.error = "Ingrese un teléfono válido"
            etTelefono.requestFocus()
            return false
        }

        // Correo
        if (correo.isEmpty()) {
            etCorreo.error = "El correo es obligatorio"
            etCorreo.requestFocus()
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Ingrese un correo válido"
            etCorreo.requestFocus()
            return false
        }

        // Contraseña: mínimo 8 caracteres
        if (password.isEmpty()) {
            etPassword.error = "La contraseña es obligatoria"
            etPassword.requestFocus()
            return false
        }
        if (password.length < 8) {
            etPassword.error = "Mínimo 8 caracteres"
            etPassword.requestFocus()
            return false
        }
        if (!password.any { it.isUpperCase() }) {
            etPassword.error = "Debe contener al menos una mayúscula"
            etPassword.requestFocus()
            return false
        }
        if (!password.any { it.isLowerCase() }) {
            etPassword.error = "Debe contener al menos una minúscula"
            etPassword.requestFocus()
            return false
        }
        if (!password.any { it.isDigit() }) {
            etPassword.error = "Debe contener al menos un número"
            etPassword.requestFocus()
            return false
        }
        if (!password.any { it in "!@#\$%^&*()_+-=[]{}|;':\",./<>?" }) {
            etPassword.error = "Debe contener al menos un carácter especial (!@#\$%...)"
            etPassword.requestFocus()
            return false
        }

        // Confirmar contraseña
        if (repetirPassword.isEmpty()) {
            etRepetirPassword.error = "Repita su contraseña"
            etRepetirPassword.requestFocus()
            return false
        }
        if (password != repetirPassword) {
            tilRepetirPassword.error = "Las contraseñas no coinciden"
            etRepetirPassword.requestFocus()
            return false
        } else {
            tilRepetirPassword.error = null
        }

        return true
    }

    private fun irAlLogin() {
        val intent = Intent(this, PageLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}