package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.repository.PasswordResetRepository
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch

/**
 * Paso 2 de la recuperación: solo comprueba que el código sea correcto.
 * La contraseña nueva se pide en NuevaPasswordActivity.
 */
class VerificarCodigoActivity : AppCompatActivity() {

    private lateinit var repository: PasswordResetRepository
    private lateinit var cajas: List<EditText>
    private lateinit var btnContinuar: Button
    private lateinit var txtError: TextView

    private var correo = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_verificar_codigo)

        val db = CitaMedDatabase.getInstance(this)
        repository = PasswordResetRepository(db.usuarioDao(), db.passwordResetCodeDao())

        correo = intent.getStringExtra("USER_EMAIL") ?: ""

        cajas = listOf(
            findViewById(R.id.box1),
            findViewById(R.id.box2),
            findViewById(R.id.box3),
            findViewById(R.id.box4)
        )
        btnContinuar = findViewById(R.id.btnContinuar)
        txtError = findViewById(R.id.txtError)

        findViewById<TextView>(R.id.txtInstruccion).text =
            "Le enviamos un código de 4 números a $correo"

        configurarCajas()

        btnContinuar.setOnClickListener { verificar() }

        findViewById<TextView>(R.id.txtReenviar).setOnClickListener { reenviar() }
        findViewById<TextView>(R.id.txtVolver).setOnClickListener { finish() }

        cajas[0].requestFocus()
        mostrarTeclado(cajas[0])
    }

    private fun configurarCajas() {
        cajas.forEachIndexed { indice, caja ->

            caja.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    txtError.visibility = View.GONE
                    // Al escribir un número, saltar a la siguiente cajita
                    if (s?.length == 1 && indice < cajas.lastIndex) {
                        cajas[indice + 1].requestFocus()
                    }
                    btnContinuar.isEnabled = codigoCompleto()
                }
            })

            // Borrar en una cajita vacía devuelve el foco a la anterior.
            // Sin esto, quien se equivoca queda atrapado.
            caja.setOnKeyListener { _, keyCode, evento ->
                if (keyCode == KeyEvent.KEYCODE_DEL &&
                    evento.action == KeyEvent.ACTION_DOWN &&
                    caja.text.isEmpty() &&
                    indice > 0
                ) {
                    cajas[indice - 1].setText("")
                    cajas[indice - 1].requestFocus()
                    true
                } else {
                    false
                }
            }
        }
    }

    private fun codigoCompleto(): Boolean = cajas.all { it.text.length == 1 }

    private fun codigoIngresado(): String = cajas.joinToString("") { it.text.toString() }

    private fun verificar() {
        val codigo = codigoIngresado()
        btnContinuar.isEnabled = false
        btnContinuar.text = "Comprobando..."

        lifecycleScope.launch {
            val resultado = repository.validarCodigo(correo, codigo)

            btnContinuar.text = "Continuar"

            resultado.onSuccess {
                val i = Intent(this@VerificarCodigoActivity, NuevaPasswordActivity::class.java)
                i.putExtra("USER_EMAIL", correo)
                i.putExtra("CODIGO", codigo)
                startActivity(i)
                finish()
            }.onFailure { error ->
                btnContinuar.isEnabled = true
                txtError.text = error.message ?: "El código no es correcto"
                txtError.visibility = View.VISIBLE
                // Limpiar para que pueda reintentar sin borrar a mano
                cajas.forEach { it.setText("") }
                cajas[0].requestFocus()
            }
        }
    }

    private fun reenviar() {
        lifecycleScope.launch {
            repository.solicitarCodigo(correo)
                .onSuccess {
                    cajas.forEach { it.setText("") }
                    cajas[0].requestFocus()
                    txtError.visibility = View.GONE
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        "Le enviamos un código nuevo. Revise su correo.",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                .onFailure {
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        it.message ?: "No pudimos enviar el código",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
        }
    }

    private fun mostrarTeclado(vista: View) {
        vista.post {
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(vista, InputMethodManager.SHOW_IMPLICIT)
        }
    }
}