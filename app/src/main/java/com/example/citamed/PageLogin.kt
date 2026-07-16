package com.example.citamed

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.citamed.Database.CitaMedDatabase
import com.example.citamed.Security.Password
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PageLogin : AppCompatActivity() {

    private lateinit var db: CitaMedDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Ya inició sesión antes: saltar directo al inicio
        if (SesionManager.haySesion(this)) {
            val i = Intent(this, PaginaPrincipal::class.java)
            i.putExtra("USER_ID", SesionManager.id(this))
            i.putExtra("USER_EMAIL", SesionManager.email(this))
            i.putExtra("USER_NOMBRE", SesionManager.nombre(this))
            i.putExtra("USER_APELLIDO", SesionManager.apellido(this))
            startActivity(i)
            finish()
            return
        }
        setContentView(R.layout.activity_page_login)

        db = CitaMedDatabase.getInstance(this)

        val mail = findViewById<EditText>(R.id.txt_mailLogin)
        val password = findViewById<EditText>(R.id.txt_pswLogin)
        val login = findViewById<Button>(R.id.bt_Login)
        val registro = findViewById<TextView>(R.id.txt_cuenta)
        val olvido = findViewById<TextView>(R.id.txt_olvido)
        olvido.setOnClickListener {
            startActivity(Intent(this, RecuperarPasswordActivity::class.java))
        }
        login.setOnClickListener {
            val correo = mail.text.toString().trim()
            val clave = password.text.toString().trim()

            if (correo.isEmpty() || clave.isEmpty()) {
                mostrarMensaje("Complete todos los campos", R.color.azul_marca)
                return@setOnClickListener
            }

            login.isEnabled = false  // evita doble toque mientras consulta

            lifecycleScope.launch {
                // Buscar el usuario por correo en la base
                val usuario = withContext(Dispatchers.IO) {
                    db.usuarioDao().buscarPorCorreo(correo)
                }

                // Verificar que exista Y que la contraseña coincida (bcrypt)
                val credencialesOk = usuario != null &&
                        Password.verificar(clave, usuario.password)

                login.isEnabled = true

                if (credencialesOk) {
                    SesionManager.guardar(
                        this@PageLogin,
                        usuario!!.id,
                        usuario.email,
                        usuario.first_name,
                        usuario.last_name
                    )
                    Snackbar.make(
                        findViewById(android.R.id.content),
                        "¡Bienvenido a CitaMed!",
                        Snackbar.LENGTH_LONG
                    ).setBackgroundTint(getColor(R.color.verde_confirmacion))
                        .setTextColor(getColor(R.color.blanco))
                        .centrarTexto()
                        .addCallback(object : Snackbar.Callback() {
                            override fun onDismissed(snackbar: Snackbar, event: Int) {
                                val intent = Intent(this@PageLogin, PaginaPrincipal::class.java)
                                intent.putExtra("USER_ID", usuario!!.id)
                                intent.putExtra("USER_EMAIL", usuario.email)
                                intent.putExtra("USER_NOMBRE", usuario.first_name)
                                intent.putExtra("USER_APELLIDO", usuario.last_name)
                                startActivity(intent)
                                finish()
                            }
                        })
                        .show()
                } else {
                    mostrarMensaje("Usuario o contraseña incorrectos", R.color.azul_noche)
                }
            }
        }

        registro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }
    }

    private fun mostrarMensaje(texto: String, colorFondo: Int) {
        Snackbar.make(findViewById(android.R.id.content), texto, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(colorFondo))
            .setTextColor(getColor(R.color.blanco))
            .centrarTexto()
            .show()
    }

    private fun Snackbar.centrarTexto(): Snackbar {
        val content = (view as? android.view.ViewGroup)?.getChildAt(0) as? android.view.ViewGroup
        (content?.getChildAt(0) as? TextView)?.textAlignment = View.TEXT_ALIGNMENT_CENTER
        return this
    }
}