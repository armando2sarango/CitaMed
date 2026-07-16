package com.example.citamed.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.citamed.data.Cita
import com.example.citamed.data.Especialidad
import com.example.citamed.data.Horario
import com.example.citamed.data.Medico
import com.example.citamed.data.MedicoEspecialidad
import com.example.citamed.data.PasswordResetCode
import com.example.citamed.data.Usuario
import com.example.citamed.daos.CitaDao
import com.example.citamed.daos.EspecialidadDao
import com.example.citamed.daos.HorarioDao
import com.example.citamed.daos.MedicoDao
import com.example.citamed.daos.MedicoEspecialidadDao
import com.example.citamed.daos.PasswordResetCodeDao
import com.example.citamed.daos.UsuarioDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Usuario::class,
        Especialidad::class,
        Medico::class,
        MedicoEspecialidad::class,
        Horario::class,
        Cita::class,
        PasswordResetCode::class
    ],
    version = 3
)
abstract class CitaMedDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun especialidadDao(): EspecialidadDao
    abstract fun medicoDao(): MedicoDao
    abstract fun medicoEspecialidadDao(): MedicoEspecialidadDao
    abstract fun horarioDao(): HorarioDao
    abstract fun citaDao(): CitaDao
    abstract fun passwordResetCodeDao(): PasswordResetCodeDao

    companion object {
        @Volatile
        private var INSTANCE: CitaMedDatabase? = null

        fun getInstance(context: Context): CitaMedDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    CitaMedDatabase::class.java,
                    "citamed.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            CoroutineScope(Dispatchers.IO).launch {
                                precargarDatos(getInstance(context))
                            }
                        }
                    })
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}