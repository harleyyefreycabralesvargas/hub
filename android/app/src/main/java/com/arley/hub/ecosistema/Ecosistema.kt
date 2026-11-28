package com.arley.hub.ecosistema

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent

/** Puente con el resto de apps HC por Intents (contrato: escaner/ECOSISTEMA.md). */
object Ecosistema {
    const val FINANZAS = "com.arley.finanzas"
    const val ACCION_REGISTRAR = "com.arley.finanzas.action.REGISTRAR"
    const val NOTAS = "com.arley.notas"

    val bancos = listOf(
        "NEQUI" to "Nequi", "BANCOLOMBIA" to "Bancolombia", "DAVIPLATA" to "Daviplata", "DAVIVIENDA" to "Davivienda",
        "NU" to "Nu", "LULO" to "Lulo Bank", "BOGOTA" to "Banco de Bogotá", "EFECTIVO" to "Efectivo", "OTRO" to "Otro",
    )

    fun instalada(ctx: Context, paquete: String): Boolean =
        runCatching { ctx.packageManager.getPackageInfo(paquete, 0); true }.getOrDefault(false)

    /** Manda un gasto a HC Finanzas para que lo confirmes allá. Devuelve null si salió bien o el mensaje para el usuario. */
    fun enviarAFinanzas(ctx: Context, monto: Long, comercio: String, banco: String, nota: String?, origen: String): String? {
        if (monto <= 0) return "No hay un valor para enviar."
        if (!instalada(ctx, FINANZAS)) return "HC Finanzas no está instalada en este celular."
        val i = Intent(ACCION_REGISTRAR).setPackage(FINANZAS)
            .putExtra("monto", monto)
            .putExtra("comercio", comercio.take(80))
            .putExtra("banco", banco)
            .putExtra("nota", nota?.take(200))
            .putExtra("origen", origen)
            .putExtra("fecha", System.currentTimeMillis())
            .putExtra("tipo", "EXPENSE")
        return try { ctx.startActivity(i); null }
        catch (_: ActivityNotFoundException) { "Actualiza HC Finanzas: tu versión aún no recibe gastos de otras apps." }
        catch (_: SecurityException) { "HC Finanzas no aceptó el gasto." }
    }

    /** Crea una nota nueva en HC Notas con ese texto (usa el "Compartir" normal de Android, dirigido a HC Notas). */
    fun enviarANotas(ctx: Context, titulo: String, texto: String): Boolean {
        if (!instalada(ctx, NOTAS)) return false
        val i = Intent(Intent.ACTION_SEND).setType("text/plain").setPackage(NOTAS)
            .putExtra(Intent.EXTRA_SUBJECT, titulo).putExtra(Intent.EXTRA_TEXT, texto)
        return try { ctx.startActivity(i); true } catch (_: ActivityNotFoundException) { false }
    }
}
