package com.arley.hub.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** Diálogo con un campo de texto (renombrar, pegar una lista…). */
@Composable
fun DialogoTexto(
    titulo: String,
    inicial: String,
    etiqueta: String,
    textoOk: String = "Guardar",
    unaLinea: Boolean = true,
    cancelar: () -> Unit,
    confirmar: (String) -> Unit,
) {
    var t by remember { mutableStateOf(inicial) }
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(titulo) },
        text = { Campo(t, { t = it }, etiqueta, unaLinea = unaLinea) },
        confirmButton = { TextButton(onClick = { confirmar(t) }, enabled = t.isNotBlank()) { Text(textoOk) } },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } },
    )
}

@Composable
fun DialogoConfirmar(titulo: String, detalle: String, textoOk: String, cancelar: () -> Unit, confirmar: () -> Unit) {
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(titulo) },
        text = { Text(detalle) },
        confirmButton = { TextButton(onClick = confirmar) { Text(textoOk, color = MaterialTheme.colorScheme.error) } },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } },
    )
}

private val paleta = listOf(
    Color(0xFFF97316), Color(0xFF0EA5E9), Color(0xFF8B5CF6), Color(0xFF10B981),
    Color(0xFFEC4899), Color(0xFFEAB308), Color(0xFF14B8A6), Color(0xFFEF4444),
)

/** Círculo con la inicial; el color sale del nombre, así cada cosa siempre se ve igual. */
@Composable
fun Avatar(nombre: String, tam: Dp = 40.dp) {
    val color = paleta[kotlin.math.abs(nombre.lowercase().hashCode()) % paleta.size]
    Box(Modifier.size(tam).background(color, CircleShape), contentAlignment = Alignment.Center) {
        Text(nombre.trim().take(1).uppercase(), color = Color.White, style = MaterialTheme.typography.titleMedium)
    }
}

fun compartirTexto(ctx: Context, texto: String) {
    val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
    runCatching { ctx.startActivity(Intent.createChooser(i, "Compartir")) }
}
