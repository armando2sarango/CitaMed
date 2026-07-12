package com.example.citamed

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.util.Patterns
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.Security.Password
import com.example.citamed.data.Usuario
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class RegistroActivity : AppCompatActivity() {

    private lateinit var etPrimerNombre: TextInputEditText
    private lateinit var etSegundoNombre: TextInputEditText
    private lateinit var etPrimerApellido: TextInputEditText
    private lateinit var etSegundoApellido: TextInputEditText
    private lateinit var etCedula: TextInputEditText
    private lateinit var etFechaNacimiento: TextInputEditText
    private lateinit var etTelefono: TextInputEditText
    private lateinit var etDireccion: TextInputEditText
    private lateinit var etCorreo: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var etRepetirPassword: TextInputEditText
    private lateinit var tilRepetirPassword: TextInputLayout
    private lateinit var btnRegistrarse: Button
    private lateinit var txtYaTienesCuenta: TextView

    private lateinit var db: CitaMedDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        // Inicializar vistas
        etPrimerNombre = findViewById(R.id.etPrimerNombre)
        etSegundoNombre = findViewById(R.id.etSegundoNombre)
        etPrimerApellido = findViewById(R.id.etPrimerApellido)
        etSegundoApellido = findViewById(R.id.etSegundoApellido)
        etCedula = findViewById(R.id.etCedula)
        etFechaNacimiento = findViewById(R.id.etFechaNacimiento)
        etTelefono = findViewById(R.id.etTelefono)
        etDireccion = findViewById(R.id.etDireccion)
        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etPassword)
        etRepetirPassword = findViewById(R.id.etRepetirPassword)
        tilRepetirPassword = findViewById(R.id.tilRepetirPassword)
        btnRegistrarse = findViewById(R.id.btnRegistrarse)
        txtYaTienesCuenta = findViewById(R.id.txtYaTienesCuenta)

        db = CitaMedDatabase.getInstance(this)

        // Limitar cédula y teléfono a 10 dígitos desde el teclado
        etCedula.filters = arrayOf(InputFilter.LengthFilter(10))
        etTelefono.filters = arrayOf(InputFilter.LengthFilter(10))

        configurarValidacionEnVivo()

        // DatePicker al tocar fecha de nacimiento
        etFechaNacimiento.setOnClickListener {
            val calendario = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, anio, mes, dia ->
                    val fecha = "%02d/%02d/%d".format(dia, mes + 1, anio)
                    etFechaNacimiento.setText(fecha)
                    etFechaNacimiento.error = null
                },
                calendario.get(Calendar.YEAR) - 18,
                calendario.get(Calendar.MONTH),
                calendario.get(Calendar.DAY_OF_MONTH)
            ).apply {
                datePicker.maxDate = Calendar.getInstance().timeInMillis
            }.show()
        }

        // Botón registrarse
        btnRegistrarse.setOnClickListener {
            if (validarFormulario()) {
                registrarUsuario()
            }
        }

        txtYaTienesCuenta.setOnClickListener {
            irAlLogin()
        }
    }

    // ---------- GUARDAR EN LA BASE ----------

    private fun registrarUsuario() {
        // Leer los valores
        val primerNombre = etPrimerNombre.text.toString().trim()
        val segundoNombre = etSegundoNombre.text.toString().trim()
        val primerApellido = etPrimerApellido.text.toString().trim()
        val segundoApellido = etSegundoApellido.text.toString().trim()
        val cedula = etCedula.text.toString().trim()
        val fechaNac = etFechaNacimiento.text.toString().trim()
        val telefono = etTelefono.text.toString().trim()
        val direccion = etDireccion.text.toString().trim()
        val correo = etCorreo.text.toString().trim()
        val password = etPassword.text.toString()

        btnRegistrarse.isEnabled = false  // evita doble toque

        lifecycleScope.launch {
            // ¿Ya existe el correo?
            val existente = withContext(Dispatchers.IO) {
                db.usuarioDao().buscarPorCorreo(correo)
            }
            if (existente != null) {
                etCorreo.error = "Ese correo ya está registrado"
                etCorreo.requestFocus()
                btnRegistrarse.isEnabled = true
                return@launch
            }

            // Crear usuario con contraseña hasheada
            val nuevoUsuario = Usuario(
                first_name = primerNombre,
                second_name = if (segundoNombre.isEmpty()) null else segundoNombre,
                last_name = primerApellido,
                second_last_name = if (segundoApellido.isEmpty()) null else segundoApellido,
                cedula = cedula,
                fecha_nacimiento = fechaNac,
                telefono = telefono,
                direccion = if (direccion.isEmpty()) null else direccion,
                email = correo,
                password = Password.hashear(password)
            )

            withContext(Dispatchers.IO) {
                db.usuarioDao().insertar(nuevoUsuario)
            }

            // Éxito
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

    private fun configurarValidacionEnVivo() {
        etPrimerNombre.setOnFocusChangeListener { _, f -> if (!f) validarPrimerNombre() }
        etPrimerApellido.setOnFocusChangeListener { _, f -> if (!f) validarPrimerApellido() }
        etCedula.setOnFocusChangeListener { _, f -> if (!f) validarCedula() }
        etTelefono.setOnFocusChangeListener { _, f -> if (!f) validarTelefono() }
        etCorreo.setOnFocusChangeListener { _, f -> if (!f) validarCorreo() }
        etPassword.setOnFocusChangeListener { _, f -> if (!f) validarPassword() }
        etRepetirPassword.setOnFocusChangeListener { _, f -> if (!f) validarRepetirPassword() }

        limpiarErrorAlEscribir(etPrimerNombre)
        limpiarErrorAlEscribir(etPrimerApellido)
        limpiarErrorAlEscribir(etCedula)
        limpiarErrorAlEscribir(etTelefono)
        limpiarErrorAlEscribir(etCorreo)
        limpiarErrorAlEscribir(etPassword)
        etRepetirPassword.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                etRepetirPassword.error = null
                tilRepetirPassword.error = null
            }
        })
    }

    private fun limpiarErrorAlEscribir(campo: TextInputEditText) {
        campo.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                campo.error = null
            }
        })
    }

    // ---------- Validaciones por campo ----------

    private fun validarPrimerNombre(): Boolean {
        val v = etPrimerNombre.text.toString().trim()
        if (v.isEmpty()) {
            etPrimerNombre.error = "El primer nombre es obligatorio"
            return false
        }
        return true
    }

    private fun validarPrimerApellido(): Boolean {
        val v = etPrimerApellido.text.toString().trim()
        if (v.isEmpty()) {
            etPrimerApellido.error = "El primer apellido es obligatorio"
            return false
        }
        return true
    }

    private fun validarCedula(): Boolean {
        val cedula = etCedula.text.toString().trim()
        if (cedula.isEmpty()) {
            etCedula.error = "La cédula es obligatoria"
            return false
        }
        if (cedula.length != 10) {
            etCedula.error = "La cédula debe tener 10 dígitos"
            return false
        }
        return true
    }

    private fun validarFecha(): Boolean {
        val fecha = etFechaNacimiento.text.toString().trim()
        if (fecha.isEmpty()) {
            etFechaNacimiento.error = "Seleccione su fecha de nacimiento"
            return false
        }
        return true
    }

    private fun validarTelefono(): Boolean {
        val telefono = etTelefono.text.toString().trim()
        if (telefono.isEmpty()) {
            etTelefono.error = "El teléfono es obligatorio"
            return false
        }
        if (telefono.length < 9 || telefono.length > 10) {
            etTelefono.error = "El teléfono debe tener entre 9 y 10 dígitos"
            return false
        }
        return true
    }

    private fun validarCorreo(): Boolean {
        val correo = etCorreo.text.toString().trim()
        if (correo.isEmpty()) {
            etCorreo.error = "El correo es obligatorio"
            return false
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
            etCorreo.error = "Ingrese un correo válido"
            return false
        }
        return true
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
        val repetirPassword = etRepetirPassword.text.toString()
        if (repetirPassword.isEmpty()) {
            etRepetirPassword.error = "Repita su contraseña"
            return false
        }
        if (password != repetirPassword) {
            tilRepetirPassword.error = "Las contraseñas no coinciden"
            return false
        }
        tilRepetirPassword.error = null
        return true
    }

    private fun validarFormulario(): Boolean {
        if (!validarPrimerNombre()) { etPrimerNombre.requestFocus(); return false }
        if (!validarPrimerApellido()) { etPrimerApellido.requestFocus(); return false }
        if (!validarCedula()) { etCedula.requestFocus(); return false }
        if (!validarFecha()) { etFechaNacimiento.requestFocus(); return false }
        if (!validarTelefono()) { etTelefono.requestFocus(); return false }
        if (!validarCorreo()) { etCorreo.requestFocus(); return false }
        if (!validarPassword()) { etPassword.requestFocus(); return false }
        if (!validarRepetirPassword()) { etRepetirPassword.requestFocus(); return false }
        return true
    }

    private fun irAlLogin() {
        val intent = Intent(this, PageLogin::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}