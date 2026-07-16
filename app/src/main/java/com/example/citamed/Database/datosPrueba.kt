package com.example.citamed.Database

import com.example.citamed.data.Cita
import com.example.citamed.data.Especialidad
import com.example.citamed.data.EstadoCita
import com.example.citamed.data.Horario
import com.example.citamed.data.Medico
import com.example.citamed.data.MedicoEspecialidad
import com.example.citamed.data.Usuario
import java.util.Calendar
import com.example.citamed.Security.Password

suspend fun precargarDatos(db: CitaMedDatabase) {
    val espDao = db.especialidadDao()
    val medDao = db.medicoDao()
    val medEspDao = db.medicoEspecialidadDao()
    val horDao = db.horarioDao()
    val usuDao = db.usuarioDao()
    val citaDao = db.citaDao()

    // ── SEDE ──
    val sedeCitaMed = "CitaMed · Centro Médico La Y"

    // ── ESPECIALIDADES ──
    val cardio = Especialidad(
        nombre = "Cardiología", nombre_sencillo = "Corazón", imagen = "ic_corazon"
    )
    val general = Especialidad(
        nombre = "Consulta general", nombre_sencillo = "Medicina general", imagen = "ic_medicina"
    )
    val oftal = Especialidad(
        nombre = "Oftalmología", nombre_sencillo = "Ojos", imagen = "ic_ojos"
    )
    val odonto = Especialidad(
        nombre = "Odontología", nombre_sencillo = "Dentista", imagen = "ic_dentista"
    )
    val trauma = Especialidad(
        nombre = "Traumatología", nombre_sencillo = "Huesos y articulaciones", imagen = "ic_huesos"
    )
    val pediatria = Especialidad(
        nombre = "Pediatría", nombre_sencillo = "Niños", imagen = "ic_ninos"
    )
    val derma = Especialidad(
        nombre = "Dermatología", nombre_sencillo = "Piel", imagen = "ic_piel"
    )
    val gineco = Especialidad(
        nombre = "Ginecología", nombre_sencillo = "Salud de la mujer", imagen = "ic_mujer"
    )

    listOf(cardio, general, oftal, odonto, trauma, pediatria, derma, gineco)
        .forEach { espDao.insertar(it) }

    // ── MÉDICOS ──
    val drPerez = Medico(
        first_name = "Juan", second_name = "Carlos",
        last_name = "Pérez", second_last_name = "Gómez",
        email = "juan.perez@citamed.com", cellphone = 987654321,
        sede = sedeCitaMed, consultorio = 3
    )
    val draRuiz = Medico(
        first_name = "Ana", second_name = "María",
        last_name = "Ruiz", second_last_name = "Torres",
        email = "ana.ruiz@citamed.com", cellphone = 991234567,
        sede = sedeCitaMed, consultorio = 5
    )
    val drLopez = Medico(
        first_name = "Carlos", second_name = "Andrés",
        last_name = "López", second_last_name = "Vega",
        email = "carlos.lopez@citamed.com", cellphone = 998877665,
        sede = sedeCitaMed, consultorio = 2
    )
    val draMora = Medico(
        first_name = "Lucía", second_name = "Elena",
        last_name = "Mora", second_last_name = "Salazar",
        email = "lucia.mora@citamed.com", cellphone = 993456789,
        sede = sedeCitaMed, consultorio = 7
    )
    val drCastro = Medico(
        first_name = "Miguel", second_name = "Ángel",
        last_name = "Castro", second_last_name = "Núñez",
        email = "miguel.castro@citamed.com", cellphone = 995566778,
        sede = sedeCitaMed, consultorio = 4
    )
    val draVaca = Medico(
        first_name = "Sofía", second_name = "Isabel",
        last_name = "Vaca", second_last_name = "Andrade",
        email = "sofia.vaca@citamed.com", cellphone = 996677889,
        sede = sedeCitaMed, consultorio = 6
    )
    val drSalcedo = Medico(
        first_name = "Ricardo", second_name = "Javier",
        last_name = "Salcedo", second_last_name = "Ponce",
        email = "ricardo.salcedo@citamed.com", cellphone = 992233445,
        sede = sedeCitaMed, consultorio = 8
    )
    val draAndrade = Medico(
        first_name = "Verónica", second_name = "Alexandra",
        last_name = "Andrade", second_last_name = "Cabrera",
        email = "veronica.andrade@citamed.com", cellphone = 994455667,
        sede = sedeCitaMed, consultorio = 1
    )
    val drJaramillo = Medico(
        first_name = "Patricio", second_name = "Xavier",
        last_name = "Jaramillo", second_last_name = "Reinoso",
        email = "patricio.jaramillo@citamed.com", cellphone = 997788990,
        sede = sedeCitaMed, consultorio = 9
    )
    val draHerrera = Medico(
        first_name = "Gabriela", second_name = "Cristina",
        last_name = "Herrera", second_last_name = "León",
        email = "gabriela.herrera@citamed.com", cellphone = 990011223,
        sede = sedeCitaMed, consultorio = 10
    )
    val drCevallos = Medico(
        first_name = "Fernando", second_name = "David",
        last_name = "Cevallos", second_last_name = "Yépez",
        email = "fernando.cevallos@citamed.com", cellphone = 993344556,
        sede = sedeCitaMed, consultorio = 11
    )
    val draParedes = Medico(
        first_name = "Mónica", second_name = "Fernanda",
        last_name = "Paredes", second_last_name = "Iturralde",
        email = "monica.paredes@citamed.com", cellphone = 996655443,
        sede = sedeCitaMed, consultorio = 12
    )
    val drVillacis = Medico(
        first_name = "Esteban", second_name = "Rodrigo",
        last_name = "Villacís", second_last_name = "Almeida",
        email = "esteban.villacis@citamed.com", cellphone = 998899001,
        sede = sedeCitaMed, consultorio = 13
    )
    val draZambrano = Medico(
        first_name = "Daniela", second_name = "Estefanía",
        last_name = "Zambrano", second_last_name = "Bravo",
        email = "daniela.zambrano@citamed.com", cellphone = 991122334,
        sede = sedeCitaMed, consultorio = 14
    )
    val drChiriboga = Medico(
        first_name = "Andrés", second_name = "Sebastián",
        last_name = "Chiriboga", second_last_name = "Costales",
        email = "andres.chiriboga@citamed.com", cellphone = 995544332,
        sede = sedeCitaMed, consultorio = 15
    )
    val draOrtega = Medico(
        first_name = "Paola", second_name = "Alejandra",
        last_name = "Ortega", second_last_name = "Viteri",
        email = "paola.ortega@citamed.com", cellphone = 997766554,
        sede = sedeCitaMed, consultorio = 16
    )
    val drBenitez = Medico(
        first_name = "Jorge", second_name = "Luis",
        last_name = "Benítez", second_last_name = "Moncayo",
        email = "jorge.benitez@citamed.com", cellphone = 992211003,
        sede = sedeCitaMed, consultorio = 17
    )
    val draTapia = Medico(
        first_name = "Carmen", second_name = "Rocío",
        last_name = "Tapia", second_last_name = "Ordóñez",
        email = "carmen.tapia@citamed.com", cellphone = 994433221,
        sede = sedeCitaMed, consultorio = 18
    )

    listOf(
        drPerez, draRuiz, drLopez, draMora, drCastro, draVaca,
        drSalcedo, draAndrade, drJaramillo, draHerrera, drCevallos,
        draParedes, drVillacis, draZambrano, drChiriboga, draOrtega,
        drBenitez, draTapia
    ).forEach { medDao.insertar(it) }

    // ── ASIGNACIONES: médico ↔ especialidad ↔ días ──
    // Une la relación N:M y la plantilla semanal en un solo lugar,
    // para que nunca quede un médico asignado sin horarios.
    // Devuelve los horarios creados, en el mismo orden de los días.
    suspend fun asignar(
        medico: Medico,
        especialidad: Especialidad,
        vararg dias: String
    ): List<Horario> {
        medEspDao.insertar(
            MedicoEspecialidad(medico_id = medico.id, especialidad_id = especialidad.id)
        )
        return dias.map { dia ->
            val horario = Horario(
                doctor_id = medico.id,
                especialidad_id = especialidad.id,
                dia = dia,
                start_date = 0,
                end_date = 0
            )
            horDao.insertar(horario)
            horario
        }
    }

    // Consulta general — 4 médicos
    val hPerezGeneral = asignar(drPerez, general, "Lunes", "Jueves")
    asignar(drJaramillo, general, "Martes", "Viernes")
    asignar(draHerrera, general, "Miércoles", "Sábado")
    val hCevallosGeneral = asignar(drCevallos, general, "Lunes", "Jueves")

    // Cardiología — 3 médicos (Pérez atiende dos especialidades: muestra el N:M)
    asignar(drPerez, cardio, "Miércoles")
    val hSalcedoCardio = asignar(drSalcedo, cardio, "Martes", "Viernes")
    asignar(draAndrade, cardio, "Lunes", "Jueves")

    // Oftalmología — 3 médicos
    val hRuizOftal = asignar(draRuiz, oftal, "Martes", "Viernes")
    val hParedesOftal = asignar(draParedes, oftal, "Lunes", "Miércoles")
    asignar(drVillacis, oftal, "Jueves")

    // Odontología — 2 médicos
    val hLopezOdonto = asignar(drLopez, odonto, "Jueves")
    asignar(draZambrano, odonto, "Martes", "Viernes")

    // Traumatología — 2 médicos
    val hMoraTrauma = asignar(draMora, trauma, "Viernes")
    asignar(drChiriboga, trauma, "Lunes", "Miércoles")

    // Pediatría — 2 médicos (Castro también atiende Dermatología)
    asignar(drCastro, pediatria, "Lunes")
    asignar(draOrtega, pediatria, "Martes", "Viernes")

    // Dermatología — 2 médicos
    asignar(drCastro, derma, "Miércoles")
    val hBenitezDerma = asignar(drBenitez, derma, "Lunes", "Jueves")

    // Ginecología — 2 médicos
    asignar(draVaca, gineco, "Jueves")
    asignar(draTapia, gineco, "Martes", "Sábado")

    // ── USUARIO DE PRUEBA ──
    val jose = Usuario(
        first_name = "José",
        second_name = "Armando",
        last_name = "Sarango",
        second_last_name = "Cuenca",
        cedula = "1150122511",
        direccion = "Lucha de los Pobres",
        fecha_nacimiento = "01/10/2002",
        telefono = "0989015186",
        email = "armandosarango202@gmail.com",
        password = Password.hashear("12345678Ab.")
    )
    usuDao.insertar(jose)

    // ── CITAS DE PRUEBA ──
    // Genera una fecha real que caiga en el día de la semana del horario.
    // semanas negativas = pasado, positivas = futuro.
    fun fechaEn(semanas: Int, diaSemana: Int, hora: Int, minuto: Int): Long {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.add(Calendar.WEEK_OF_YEAR, semanas)
        cal.set(Calendar.DAY_OF_WEEK, diaSemana)
        cal.set(Calendar.HOUR_OF_DAY, hora)
        cal.set(Calendar.MINUTE, minuto)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }

    val citas = listOf(
        // ── HISTORIAL: ya asistió ──
        Cita(
            usuario_id = jose.id,
            horario_id = hRuizOftal[0].id,                       // Oftalmología · martes
            consultorio = draRuiz.consultorio,
            fecha = fechaEn(-10, Calendar.TUESDAY, 9, 0),
            estado = EstadoCita.ASISTIO
        ),
        Cita(
            usuario_id = jose.id,
            horario_id = hPerezGeneral[0].id,                    // Consulta general · lunes
            consultorio = drPerez.consultorio,
            fecha = fechaEn(-6, Calendar.MONDAY, 10, 30),
            estado = EstadoCita.ASISTIO
        ),
        Cita(
            usuario_id = jose.id,
            horario_id = hLopezOdonto[0].id,                     // Odontología · jueves
            consultorio = drLopez.consultorio,
            fecha = fechaEn(-4, Calendar.THURSDAY, 14, 0),
            estado = EstadoCita.ASISTIO
        ),

        // ── HISTORIAL: canceladas ──
        Cita(
            usuario_id = jose.id,
            horario_id = hMoraTrauma[0].id,                      // Traumatología · viernes
            consultorio = draMora.consultorio,
            fecha = fechaEn(-3, Calendar.FRIDAY, 15, 30),
            estado = EstadoCita.CANCELADA
        ),
        Cita(
            usuario_id = jose.id,
            horario_id = hSalcedoCardio[0].id,                   // Cardiología · martes
            consultorio = drSalcedo.consultorio,
            fecha = fechaEn(-1, Calendar.TUESDAY, 9, 0),
            estado = EstadoCita.CANCELADA
        ),

        // ── HISTORIAL: pendiente que ya venció ──
        // Nadie la marcó, pero la fecha pasó. Cae sola al historial.
        Cita(
            usuario_id = jose.id,
            horario_id = hBenitezDerma[0].id,                    // Dermatología · lunes
            consultorio = drBenitez.consultorio,
            fecha = fechaEn(-2, Calendar.MONDAY, 10, 30),
            estado = EstadoCita.PENDIENTE
        ),

        // ── MIS CITAS: próximas ──
        Cita(
            usuario_id = jose.id,
            horario_id = hParedesOftal[1].id,                    // Oftalmología · miércoles
            consultorio = draParedes.consultorio,
            fecha = fechaEn(2, Calendar.WEDNESDAY, 10, 30),
            estado = EstadoCita.PENDIENTE
        ),
        Cita(
            usuario_id = jose.id,
            horario_id = hCevallosGeneral[1].id,                 // Consulta general · jueves
            consultorio = drCevallos.consultorio,
            fecha = fechaEn(4, Calendar.THURSDAY, 9, 0),
            estado = EstadoCita.PENDIENTE
        )
    )

    citas.forEach { citaDao.insertar(it) }
}