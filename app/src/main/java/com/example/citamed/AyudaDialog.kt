package com.example.citamed

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView

object AyudaDialog {

    fun mostrar(context: Context, mensaje: String) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.activity_dialog_ayuda)

        // Sin esto se ve el fondo cuadrado del sistema detrás de las esquinas
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setLayout(
            (context.resources.displayMetrics.widthPixels * 0.86).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        dialog.findViewById<TextView>(R.id.txtMensajeAyuda).text = mensaje
        dialog.findViewById<Button>(R.id.btnEntendido).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }
}