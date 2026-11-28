package com.arley.hub.data

/** Una app de la familia HC: su paquete (para abrirla) y qué hace. */
data class AppHc(val paquete: String, val nombre: String, val detalle: String, val grupo: Grupo)

enum class Grupo(val titulo: String) {
    DINERO("Dinero"),
    DIA_A_DIA("Día a día"),
    HERRAMIENTAS("Herramientas"),
    SEGURIDAD("Seguridad y control"),
    OCIO("Ocio"),
}

/** Lista de las apps HC. Lógica pura: se prueba sin Android. */
object Catalogo {
    val apps = listOf(
        AppHc("com.arley.finanzas", "HC Finanzas", "Tus gastos desde SMS y notificaciones del banco", Grupo.DINERO),
        AppHc("com.arley.vaca", "HC Vaca", "Divide gastos entre amigos", Grupo.DINERO),
        AppHc("com.arley.mercado", "HC Mercado", "Lista de compras con total", Grupo.DINERO),
        AppHc("com.arley.carro", "HC Carro", "Gasolina, consumo y mantenimiento", Grupo.DINERO),
        AppHc("com.arley.calculadoras", "HC Calculadoras", "IVA, crédito, prestaciones, conversores", Grupo.DINERO),

        AppHc("com.arley.notas", "HC Notas", "Notas y recordatorios", Grupo.DIA_A_DIA),
        AppHc("com.arley.habitos", "HC Hábitos", "Rachas y recordatorios diarios", Grupo.DIA_A_DIA),
        AppHc("com.arley.tiempo", "HC Tiempo", "Cronómetro, temporizador, pomodoro", Grupo.DIA_A_DIA),
        AppHc("com.arley.vencimientos", "HC Vencimientos", "SOAT, licencias y pagos", Grupo.DIA_A_DIA),
        AppHc("com.arley.tarjetas", "HC Tarjetas", "Tarjetas de puntos con código", Grupo.DIA_A_DIA),
        AppHc("com.arley.medicinas", "HC Medicinas", "Tomas con alarma y existencias", Grupo.DIA_A_DIA),

        AppHc("com.arley.escaner", "HC Escáner", "Documentos, cédulas, recibos y QR", Grupo.HERRAMIENTAS),
        AppHc("com.arley.herramientas", "HC Herramientas", "Nivel, brújula, linterna, ruido", Grupo.HERRAMIENTAS),

        AppHc("com.arley.datos", "HC Datos", "Cartera cifrada de tus datos", Grupo.SEGURIDAD),
        AppHc("com.arley.control", "HC Control", "Controla tu PC desde el celular", Grupo.SEGURIDAD),

        AppHc("com.arley.musica", "HC Music", "Música sin anuncios", Grupo.OCIO),
    )

    fun porGrupo(): List<Pair<Grupo, List<AppHc>>> = Grupo.entries.map { g -> g to apps.filter { it.grupo == g } }.filter { it.second.isNotEmpty() }

    /** Filtra por nombre o descripción, sin tildes ni mayúsculas. */
    fun buscar(q: String, lista: List<AppHc> = apps): List<AppHc> {
        val k = sinTildes(q)
        return if (k.isEmpty()) lista else lista.filter { sinTildes(it.nombre).contains(k) || sinTildes(it.detalle).contains(k) }
    }

    /** Fija o quita una favorita. Ignora paquetes que no son del catálogo (por si una copia vieja trae una app que ya no está). */
    fun alternarFavorita(favoritas: List<String>, paquete: String): List<String> = when {
        apps.none { it.paquete == paquete } -> favoritas
        paquete in favoritas -> favoritas - paquete
        else -> favoritas + paquete
    }

    /** Las favoritas que siguen en el catálogo, en el orden en que se fijaron y sin repetir. */
    fun favoritas(favoritas: List<String>): List<AppHc> = favoritas.distinct().mapNotNull { p -> apps.firstOrNull { it.paquete == p } }

    /** «1.4.18» → «v1.4.18»; null o vacío → null (no se muestra nada). */
    fun textoVersion(versionName: String?): String? =
        versionName?.trim()?.takeIf { it.isNotEmpty() }?.let { if (it.startsWith("v", ignoreCase = true)) it else "v$it" }

    fun sinTildes(s: String): String =
        java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD).replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "").lowercase().trim()
}
