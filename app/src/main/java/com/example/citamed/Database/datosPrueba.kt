package com.example.citamed.Database

import com.example.citamed.data.Especialidad
import com.example.citamed.data.Horario
import com.example.citamed.data.Medico
import com.example.citamed.data.MedicoEspecialidad

suspend fun precargarDatos(db: CitaMedDatabase) {
    val espDao = db.especialidadDao()
    val medDao = db.medicoDao()
    val medEspDao = db.medicoEspecialidadDao()
    val horDao = db.horarioDao()

    // ── ESPECIALIDADES ──
    val cardio = Especialidad(
        nombre = "Cardiología",
        nombre_sencillo = "Corazón",
        imagen = "ic_corazon"
    )
    val general = Especialidad(
        nombre = "Consulta general",
        nombre_sencillo = "Medicina general",
        imagen = "ic_medicina"
    )
    val oftal = Especialidad(
        nombre = "Oftalmología",
        nombre_sencillo = "Ojos",
        imagen = "ic_ojos"
    )
    val odonto = Especialidad(
        nombre = "Odontología",
        nombre_sencillo = "Dentista",
        imagen = "ic_dentista"
    )
    val trauma = Especialidad(
        nombre = "Traumatología",
        nombre_sencillo = "Huesos y articulaciones",
        imagen = "ic_huesos"
    )
    val pediatria = Especialidad(
        nombre = "Pediatría",
        nombre_sencillo = "Niños",
        imagen = "ic_ninos"
    )
    val derma = Especialidad(
        nombre = "Dermatología",
        nombre_sencillo = "Piel",
        imagen = "ic_piel"
    )
    val gineco = Especialidad(
        nombre = "Ginecología",
        nombre_sencillo = "Salud de la mujer",
        imagen = "ic_mujer"
    )

    listOf(cardio, general, oftal, odonto, trauma, pediatria, derma, gineco)
        .forEach { espDao.insertar(it) }

    // ── MÉDICOS ──
    val drPerez = Medico(
        first_name = "Juan",
        second_name = "Carlos",
        last_name = "Pérez",
        second_last_name = "Gómez",
        email = "juan.perez@citamed.com",
        cellphone = 987654321,
        consultorio = 3
    )
    val draRuiz = Medico(
        first_name = "Ana",
        second_name = "María",
        last_name = "Ruiz",
        second_last_name = "Torres",
        email = "ana.ruiz@citamed.com",
        cellphone = 991234567,
        consultorio = 5
    )
    val drLopez = Medico(
        first_name = "Carlos",
        second_name = "Andrés",
        last_name = "López",
        second_last_name = "Vega",
        email = "carlos.lopez@citamed.com",
        cellphone = 998877665,
        consultorio = 2
    )
    val draMora = Medico(
        first_name = "Lucía",
        second_name = "Elena",
        last_name = "Mora",
        second_last_name = "Salazar",
        email = "lucia.mora@citamed.com",
        cellphone = 993456789,
        consultorio = 7
    )
    val drCastro = Medico(
        first_name = "Miguel",
        second_name = "Ángel",
        last_name = "Castro",
        second_last_name = "Núñez",
        email = "miguel.castro@citamed.com",
        cellphone = 995566778,
        consultorio = 4
    )
    val draVaca = Medico(
        first_name = "Sofía",
        second_name = "Isabel",
        last_name = "Vaca",
        second_last_name = "Andrade",
        email = "sofia.vaca@citamed.com",
        cellphone = 996677889,
        consultorio = 6
    )

    listOf(drPerez, draRuiz, drLopez, draMora, drCastro, draVaca)
        .forEach { medDao.insertar(it) }

    // ── RELACIÓN médico ↔ especialidad (N:M) ──
    // Dr. Pérez atiende dos especialidades (muestra el N:M)
    medEspDao.insertar(MedicoEspecialidad(medico_id = drPerez.id, especialidad_id = general.id))
    medEspDao.insertar(MedicoEspecialidad(medico_id = drPerez.id, especialidad_id = cardio.id))
    // Dra. Ruiz → Oftalmología
    medEspDao.insertar(MedicoEspecialidad(medico_id = draRuiz.id, especialidad_id = oftal.id))
    // Dr. López → Odontología
    medEspDao.insertar(MedicoEspecialidad(medico_id = drLopez.id, especialidad_id = odonto.id))
    // Dra. Mora → Traumatología
    medEspDao.insertar(MedicoEspecialidad(medico_id = draMora.id, especialidad_id = trauma.id))
    // Dr. Castro atiende dos: Pediatría y Dermatología
    medEspDao.insertar(MedicoEspecialidad(medico_id = drCastro.id, especialidad_id = pediatria.id))
    medEspDao.insertar(MedicoEspecialidad(medico_id = drCastro.id, especialidad_id = derma.id))
    // Dra. Vaca → Ginecología
    medEspDao.insertar(MedicoEspecialidad(medico_id = draVaca.id, especialidad_id = gineco.id))

    // ── HORARIOS (plantilla semanal) ──
    horDao.insertar(Horario(doctor_id = drPerez.id, especialidad_id = general.id, dia = "Lunes", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = drPerez.id, especialidad_id = cardio.id, dia = "Miércoles", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = draRuiz.id, especialidad_id = oftal.id, dia = "Martes", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = drLopez.id, especialidad_id = odonto.id, dia = "Jueves", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = draMora.id, especialidad_id = trauma.id, dia = "Viernes", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = drCastro.id, especialidad_id = pediatria.id, dia = "Lunes", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = drCastro.id, especialidad_id = derma.id, dia = "Miércoles", start_date = 0, end_date = 0))
    horDao.insertar(Horario(doctor_id = draVaca.id, especialidad_id = gineco.id, dia = "Jueves", start_date = 0, end_date = 0))
}