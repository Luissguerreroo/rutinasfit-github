package com.powerteam.rutinasfit.model

/**
 * Genera rutinas semanales según el objetivo y nivel de actividad del usuario.
 * Toda la lógica es local — sin API externa.
 */
object RoutineGenerator {

    data class Exercise(
        val name: String,
        val sets: Int,
        val reps: String,       // "12" o "30 seg" o "1 min"
        val restSeconds: Int,
        val muscleGroup: String,
        val imageKey: String = ""  // clave para drawable (opcional)
    )

    data class DayRoutine(
        val dayName: String,     // "Lunes", "Martes", ...
        val focus: String,       // "Pecho y Tríceps", "Descanso activo", etc.
        val exercises: List<Exercise>,
        val durationMin: Int,
        val caloriesEstimate: Int
    )

    data class WeeklyPlan(
        val objetivo: String,
        val nivel: String,
        val days: List<DayRoutine>
    )

    /* ═══════════════════════════════════════════
       GENERADOR PRINCIPAL
       ═══════════════════════════════════════════ */

    fun generate(objetivo: String, nivel: String): WeeklyPlan {
        val normalizedGoal = normalizeGoal(objetivo)
        val normalizedLevel = normalizeLevel(nivel)

        val days = when (normalizedLevel) {
            "principiante" -> generatePrincipiante(normalizedGoal)
            "intermedio"   -> generateIntermedio(normalizedGoal)
            "avanzado"     -> generateAvanzado(normalizedGoal)
            else           -> generateIntermedio(normalizedGoal)
        }

        return WeeklyPlan(objetivo = normalizedGoal, nivel = normalizedLevel, days = days)
    }

    /* ═══ RUTINA PRINCIPIANTE (3 días, leve) ═══ */
    private fun generatePrincipiante(goal: String): List<DayRoutine> {
        return listOf(
            DayRoutine("Lunes", "Pecho y Tríceps", listOf(
                Exercise("Press plano con mancuernas", 3, "6-8", 90, "Pecho", "press_banca_conmancuernas"),
                Exercise("Aperturas inclinadas con mancuernas", 3, "8-10", 60, "Pecho", "aperturasinclinadasconmancuernas"),
                Exercise("Apertura en máquina", 3, "8-10", 60, "Pecho", "apertura_maquina"),
                Exercise("Extensión con barra echado", 3, "8-10", 90, "Pecho/Tríceps", "extension_conbarra"),
                Exercise("Polea alta para tríceps", 3, "8-10", 60, "Tríceps", "polea_arlta"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 70, 470),
            DayRoutine("Martes", "Piernas y Femorales", listOf(
                Exercise("Aductores", 3, "8-10", 60, "Piernas", "aductores"),
                Exercise("Sentadilla en máquina Smith", 3, "8-10", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Femoral tumbado", 3, "8-10", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Femoral sentado", 3, "8-10", 60, "Femorales", "femoral_sentado"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 60, 400),
            DayRoutine("Miércoles", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 3, "8-10", 180, "Espalda", "dominda_para_moderado"),
                Exercise("Jalón en polea alta", 3, "8-10", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 3, "8-10", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Pullover en polea alta", 3, "8-10", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 3, "8-10", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 3, "8-10", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 60, 420),
            DayRoutine("Jueves", "Pecho, Tríceps y Hombros", listOf(
                Exercise("Press banca plana", 3, "8-10", 150, "Pecho", "pres_banca_plana_pecho"),
                Exercise("Press banca inclinado", 3, "8", 150, "Pecho", "press_banca_inclinado_pecho"),
                Exercise("Fondos en máquina (tríceps)", 3, "10", 120, "Tríceps", "fondos_para_triceps"),
                Exercise("Press banca agarre cerrado", 3, "8", 120, "Tríceps", "pres_banca_plana_pecho"),
                Exercise("Elevaciones laterales", 3, "12", 60, "Hombros", "elevacions_para_hombos"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 65, 500),
            DayRoutine("Viernes", "Piernas, Femorales y Aductores", listOf(
                Exercise("Sentadilla en máquina Smith", 3, "8-10", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Prensa inclinada", 3, "8-10", 90, "Piernas", "prensa_inclinada"),
                Exercise("Desplantes", 3, "10 c/pierna", 60, "Piernas", "desplantes"),
                Exercise("Extensión de cuádriceps", 3, "10-12", 60, "Piernas", "extension_cuadriceps"),
                Exercise("Femoral tumbado", 3, "10-12", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Curl femoral sentado", 3, "10-12", 60, "Femorales", "femoral_sentado"),
                Exercise("Sentadilla libre", 3, "8-10", 90, "Femorales", "sentadilla_libre"),
                Exercise("Aductores en máquina", 3, "12-15", 45, "Aductores", "aductores"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 70, 500),
            DayRoutine("Sábado", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 3, "8-10", 180, "Espalda", "dominda_para_moderado"),
                Exercise("Jalón en polea alta", 3, "8-10", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 3, "8-10", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Pullover en polea alta", 3, "8-10", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 3, "8-10", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 3, "8-10", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 60, 420),
            DayRoutine("Domingo", "Descanso", emptyList(), 0, 0)
        ).adjustForGoal(goal, "principiante")
    }

    /* ═══ RUTINA INTERMEDIO (5 días, intermedia) ═══ */
    private fun generateIntermedio(goal: String): List<DayRoutine> {
        return listOf(
            DayRoutine("Lunes", "Pecho y Tríceps", listOf(
                Exercise("Press plano con mancuernas", 4, "6-10", 90, "Pecho", "press_banca_conmancuernas"),
                Exercise("Aperturas inclinadas con mancuernas", 4, "10-12", 60, "Pecho", "aperturasinclinadasconmancuernas"),
                Exercise("Apertura en máquina", 4, "10-12", 60, "Pecho", "apertura_maquina"),
                Exercise("Polea alta para pecho", 4, "10-12", 60, "Pecho", "polea_alta"),
                Exercise("Extensión con barra echado", 4, "8-10", 90, "Pecho/Tríceps", "extension_conbarra"),
                Exercise("Polea alta para tríceps", 4, "10-12", 60, "Tríceps", "polea_arlta"),
                Exercise("Polea baja para tríceps", 4, "10-12", 60, "Tríceps", "polea_baja_triceps"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 85, 600),
            DayRoutine("Martes", "Piernas y Femorales", listOf(
                Exercise("Aductores", 4, "8-10", 60, "Piernas", "aductores"),
                Exercise("Sentadilla en máquina Smith", 4, "8-10", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Prensa inclinada", 4, "8-10", 90, "Piernas", "prensa_inclinada"),
                Exercise("Sentadilla cerrada en hack", 4, "10-12", 60, "Piernas", "sentadilla_cerrada_hack"),
                Exercise("Femoral tumbado", 4, "8-10", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Femoral sentado", 4, "8-12", 60, "Femorales", "femoral_sentado"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 80, 570),
            DayRoutine("Miércoles", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 4, "8-10", 180, "Espalda", "dominda_para_moderado"),
                Exercise("Jalón en polea alta", 4, "8-10", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 4, "8-10", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Remo con mancuerna", 4, "8-10", 180, "Espalda", "remo_con_mancuerna"),
                Exercise("Pullover en polea alta", 4, "8-10", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 4, "8-10", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 4, "8-10", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Curl bíceps con barra Z", 4, "8-10", 180, "Bíceps", "curl_para_biceps_con_barra_z"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 85, 600),
            DayRoutine("Jueves", "Pecho, Tríceps y Hombros", listOf(
                Exercise("Press banca plana", 4, "8-10", 150, "Pecho", "pres_banca_plana_pecho"),
                Exercise("Press banca inclinado", 4, "8", 150, "Pecho", "press_banca_inclinado_pecho"),
                Exercise("Fondos en máquina (pecho)", 3, "10", 120, "Pecho", "fondos_para_triceps"),
                Exercise("Press Arnold", 3, "10", 120, "Pecho/Hombros", "press_arnol_hombos"),
                Exercise("Fondos en máquina (tríceps)", 3, "10", 120, "Tríceps", "fondos_para_triceps"),
                Exercise("Press banca agarre cerrado", 3, "8", 120, "Tríceps", "pres_banca_plana_pecho"),
                Exercise("Extensión de tríceps", 3, "10", 90, "Tríceps", "extension_conbarra"),
                Exercise("Elevaciones laterales", 3, "12", 60, "Hombros", "elevacions_para_hombos"),
                Exercise("Press Arnold (final)", 3, "8", 90, "Hombros", "press_arnol_hombos"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 80, 600),
            DayRoutine("Viernes", "Piernas, Femorales y Aductores", listOf(
                Exercise("Sentadilla en máquina Smith", 4, "8-10", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Prensa inclinada", 4, "10-12", 90, "Piernas", "prensa_inclinada"),
                Exercise("Sentadilla cerrada en hack", 4, "10-12", 60, "Piernas", "sentadilla_cerrada_hack"),
                Exercise("Desplantes", 3, "12 c/pierna", 60, "Piernas", "desplantes"),
                Exercise("Extensión de cuádriceps", 4, "10-12", 60, "Piernas", "extension_cuadriceps"),
                Exercise("Femoral tumbado", 4, "10-12", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Curl femoral sentado", 4, "10-12", 60, "Femorales", "femoral_sentado"),
                Exercise("Sentadilla libre", 4, "8-10", 90, "Femorales", "sentadilla_libre"),
                Exercise("Aductores en máquina", 4, "12-15", 45, "Aductores", "aductores"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 85, 640),
            DayRoutine("Sábado", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 4, "8-10", 180, "Espalda", "dominda_para_moderado"),
                Exercise("Jalón en polea alta", 4, "8-10", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 4, "8-10", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Remo con mancuerna", 4, "8-10", 180, "Espalda", "remo_con_mancuerna"),
                Exercise("Pullover en polea alta", 4, "8-10", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 4, "8-10", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 4, "8-10", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Curl bíceps con barra Z", 4, "8-10", 180, "Bíceps", "curl_para_biceps_con_barra_z"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 85, 600),
            DayRoutine("Domingo", "Descanso", emptyList(), 0, 0)
        ).adjustForGoal(goal, "intermedio")
    }

    /* ═══ RUTINA AVANZADO (6 días, pesada) ═══ */
    private fun generateAvanzado(goal: String): List<DayRoutine> {
        return listOf(
            DayRoutine("Lunes", "Pecho y Tríceps", listOf(
                Exercise("Press plano con mancuernas", 4, "8-12", 90, "Pecho", "press_banca_conmancuernas"),
                Exercise("Aperturas inclinadas con mancuernas", 4, "12-15", 60, "Pecho", "aperturasinclinadasconmancuernas"),
                Exercise("Apertura en máquina", 4, "12-15", 60, "Pecho", "apertura_maquina"),
                Exercise("Polea alta para pecho", 4, "12-15", 60, "Pecho", "polea_alta"),
                Exercise("Extensión con barra echado", 4, "10-12", 90, "Pecho/Tríceps", "extension_conbarra"),
                Exercise("Polea alta para tríceps", 4, "12-15", 60, "Tríceps", "polea_arlta"),
                Exercise("Polea baja para tríceps", 4, "12-15", 60, "Tríceps", "polea_baja_triceps"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 95, 670),
            DayRoutine("Martes", "Piernas y Femorales", listOf(
                Exercise("Aductores", 4, "10-12", 60, "Piernas", "aductores"),
                Exercise("Sentadilla en máquina Smith", 4, "10-12", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Prensa inclinada", 5, "10-12", 90, "Piernas", "prensa_inclinada"),
                Exercise("Sentadilla cerrada en hack", 4, "12-15", 60, "Piernas", "sentadilla_cerrada_hack"),
                Exercise("Femoral tumbado", 5, "10-12", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Femoral sentado", 4, "10-15", 60, "Femorales", "femoral_sentado"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 95, 670),
            DayRoutine("Miércoles", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 4, "10-12", 180, "Espalda", "dominada_avanzado"),
                Exercise("Jalón en polea alta", 4, "10-12", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 4, "10-12", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Remo con mancuerna", 4, "10-12", 180, "Espalda", "remo_con_mancuerna"),
                Exercise("Pullover en polea alta", 4, "12", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 4, "10-12", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 4, "10-12", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Curl bíceps con barra Z", 4, "12", 180, "Bíceps", "curl_para_biceps_con_barra_z"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 95, 700),
            DayRoutine("Jueves", "Pecho, Tríceps y Hombros", listOf(
                Exercise("Press banca plana", 4, "10-12", 150, "Pecho", "pres_banca_plana_pecho"),
                Exercise("Press banca inclinado", 5, "10", 150, "Pecho", "press_banca_inclinado_pecho"),
                Exercise("Fondos en máquina (pecho)", 4, "10-12", 120, "Pecho", "fondos_para_triceps"),
                Exercise("Press Arnold", 4, "10-12", 120, "Pecho/Hombros", "press_arnol_hombos"),
                Exercise("Fondos en máquina (tríceps)", 4, "10-12", 120, "Tríceps", "fondos_para_triceps"),
                Exercise("Press banca agarre cerrado", 4, "10", 120, "Tríceps", "pres_banca_plana_pecho"),
                Exercise("Extensión de tríceps", 4, "12", 90, "Tríceps", "extension_conbarra"),
                Exercise("Elevaciones laterales", 4, "12-15", 60, "Hombros", "elevacions_para_hombos"),
                Exercise("Press Arnold (final)", 4, "10", 90, "Hombros", "press_arnol_hombos"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 95, 700),
            DayRoutine("Viernes", "Piernas, Femorales y Aductores", listOf(
                Exercise("Sentadilla en máquina Smith", 4, "10-12", 90, "Piernas", "sentadilla_maquina_smith"),
                Exercise("Prensa inclinada", 5, "10-12", 90, "Piernas", "prensa_inclinada"),
                Exercise("Sentadilla cerrada en hack", 4, "12-15", 60, "Piernas", "sentadilla_cerrada_hack"),
                Exercise("Desplantes", 4, "12 c/pierna", 60, "Piernas", "desplantes"),
                Exercise("Extensión de cuádriceps", 4, "12-15", 60, "Piernas", "extension_cuadriceps"),
                Exercise("Femoral tumbado", 5, "10-12", 60, "Femorales", "femoral_tumbadogif"),
                Exercise("Curl femoral sentado", 4, "12-15", 60, "Femorales", "femoral_sentado"),
                Exercise("Sentadilla libre", 4, "10-12", 90, "Femorales", "sentadilla_libre"),
                Exercise("Aductores en máquina", 4, "15", 45, "Aductores", "aductores"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 100, 740),
            DayRoutine("Sábado", "Espalda y Bíceps", listOf(
                Exercise("Dominadas", 4, "10-12", 180, "Espalda", "dominada_avanzado"),
                Exercise("Jalón en polea alta", 4, "10-12", 180, "Espalda", "jalon_polea_alta_espalda"),
                Exercise("Remo con barra horizontal", 4, "10-12", 180, "Espalda", "remo_para_espalda_horizontal"),
                Exercise("Remo con mancuerna", 4, "10-12", 180, "Espalda", "remo_con_mancuerna"),
                Exercise("Pullover en polea alta", 4, "12", 180, "Espalda", "pullover_en_polea_alta"),
                Exercise("Curl de bíceps con barra", 4, "10-12", 180, "Bíceps", "curl_biceps_barra"),
                Exercise("Curl inclinado alterno neutro", 4, "10-12", 180, "Bíceps", "curl_inclinado_neutro_alterno_con_mancuernas"),
                Exercise("Curl bíceps con barra Z", 4, "12", 180, "Bíceps", "curl_para_biceps_con_barra_z"),
                Exercise("Cardio: Caminadora o Bicicleta", 1, "20 min", 0, "Cardio")
            ), 95, 700),
            DayRoutine("Domingo", "Descanso / Recuperación", emptyList(), 30, 80)
        ).adjustForGoal(goal, "avanzado")
    }

    /* ═══ AJUSTE SEGÚN OBJETIVO ═══ */
    private fun List<DayRoutine>.adjustForGoal(goal: String, level: String): List<DayRoutine> {
        return when (goal) {
            "perder grasa" -> this.map { day ->
                if (day.exercises.isNotEmpty() && day.focus != "Descanso") {
                    // Añadir cardio extra para perder grasa
                    val cardioExtra = Exercise("Cardio HIIT", 1, "15 min", 0, "Cardio")
                    day.copy(
                        exercises = day.exercises + cardioExtra,
                        durationMin = day.durationMin + 15,
                        caloriesEstimate = day.caloriesEstimate + 150
                    )
                } else day
            }
            "ganar músculo" -> this.map { day ->
                if (day.exercises.isNotEmpty() && day.focus != "Descanso" && day.focus != "Descanso activo") {
                    // Más series para hipertrofia
                    day.copy(
                        exercises = day.exercises.map { ex ->
                            if (ex.sets < 5 && ex.muscleGroup != "Cardio") ex.copy(sets = ex.sets + 1)
                            else ex
                        },
                        durationMin = day.durationMin + 10,
                        caloriesEstimate = day.caloriesEstimate + 50
                    )
                } else day
            }
            else -> this // mantener peso: sin cambios
        }
    }

    /* ═══ NORMALIZACIÓN ═══ */
    private fun normalizeGoal(raw: String): String {
        val lower = raw.lowercase()
        return when {
            "grasa" in lower || "perder" in lower || "bajar" in lower
                || "lose" in lower || "fat" in lower -> "perder grasa"
            "músculo" in lower || "musculo" in lower || "ganar" in lower
                || "masa" in lower || "muscle" in lower || "gain" in lower -> "ganar músculo"
            else -> "mantener peso"
        }
    }

    private fun normalizeLevel(raw: String): String {
        val lower = raw.lowercase()
        return when {
            "principiante" in lower || "poco" in lower
                || "sedentario" in lower || "sedentary" in lower -> "principiante"
            "intermedio" in lower || "moderado" in lower || "moderadamente" in lower
                || "moderate" in lower || "lightly" in lower -> "intermedio"
            "avanzado" in lower || "atleta" in lower || "profesional" in lower
                || "professional" in lower || "athlete" in lower
                || "very_active" in lower || "advanced" in lower -> "avanzado"
            else -> "intermedio"
        }
    }

    /* ═══ CONVERSIÓN A MAP PARA FIRESTORE ═══ */
    fun weeklyPlanToMap(plan: WeeklyPlan): Map<String, Any> {
        return mapOf(
            "objetivo" to plan.objetivo,
            "nivel" to plan.nivel,
            "createdAt" to System.currentTimeMillis(),
            "days" to plan.days.map { day ->
                mapOf(
                    "dayName" to day.dayName,
                    "focus" to day.focus,
                    "durationMin" to day.durationMin,
                    "caloriesEstimate" to day.caloriesEstimate,
                    "exercises" to day.exercises.map { ex ->
                        mapOf(
                            "name" to ex.name,
                            "sets" to ex.sets,
                            "reps" to ex.reps,
                            "restSeconds" to ex.restSeconds,
                            "muscleGroup" to ex.muscleGroup,
                            "imageKey" to ex.imageKey
                        )
                    }
                )
            }
        )
    }
}
