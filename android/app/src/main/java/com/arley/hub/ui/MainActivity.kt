package com.arley.hub.ui

import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.arley.hub.data.AppHc
import com.arley.hub.data.Almacen
import com.arley.hub.data.Catalogo
import com.arley.hub.data.DatosHub
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent { HcTheme { Raiz() } }
    }
}

private fun instalada(ctx: Context, paquete: String): Boolean = ctx.packageManager.getLaunchIntentForPackage(paquete) != null

private fun versionDe(ctx: Context, paquete: String): String? =
    runCatching { Catalogo.textoVersion(ctx.packageManager.getPackageInfo(paquete, 0).versionName) }.getOrNull()

private fun icono(ctx: Context, paquete: String): ImageBitmap? =
    runCatching { ctx.packageManager.getApplicationIcon(paquete).toBitmap(128, 128).asImageBitmap() }.getOrNull()

@Composable
private fun Raiz() {
    val ctx = LocalContext.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var busqueda by rememberSaveable { mutableStateOf("") }
    // Se recalcula cada vez que vuelves al Hub: puede que hayas instalado o quitado una app.
    var refresco by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { refresco++; onPauseOrDispose { } }
    val estado = remember(refresco) { Catalogo.apps.associate { it.paquete to instalada(ctx, it.paquete) } }
    val iconos = remember(refresco) { Catalogo.apps.filter { estado[it.paquete] == true }.associate { it.paquete to icono(ctx, it.paquete) } }
    val versiones = remember(refresco) { Catalogo.apps.filter { estado[it.paquete] == true }.associate { it.paquete to versionDe(ctx, it.paquete) } }
    val instaladas = estado.values.count { it }
    val almacen = remember { Almacen(ctx.applicationContext, "hub", DatosHub.serializer(), DatosHub()) }
    LaunchedEffect(Unit) { almacen.cargar() }
    val datos by almacen.estado.collectAsState()
    val favoritas = Catalogo.favoritas(datos.favoritas)
    fun fijar(a: AppHc) {
        val estaba = a.paquete in datos.favoritas
        scope.launch {
            almacen.cambiar { it.copy(favoritas = Catalogo.alternarFavorita(it.favoritas, a.paquete)) }
            snack.showSnackbar(if (estaba) "${a.nombre} ya no es favorita" else "${a.nombre} fijada en Favoritas")
        }
    }

    MarcoApp(snack) { pad ->
        LazyVerticalGrid(
            GridCells.Fixed(3), Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = pad.calculateTopPadding() + 4.dp, bottom = pad.calculateBottomPadding() + 24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Encabezado("HC Hub", "$instaladas de ${Catalogo.apps.size} apps instaladas" + if (favoritas.isEmpty()) ". Mantén pulsada una app para fijarla." else "")
                    Campo(busqueda, { busqueda = it }, "Buscar app")
                }
            }
            if (busqueda.isNotBlank()) {
                val r = Catalogo.buscar(busqueda)
                if (r.isEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Ninguna app coincide con «$busqueda».", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                items(r, key = { it.paquete }) { a -> Ficha(a, estado[a.paquete] == true, iconos[a.paquete], versiones[a.paquete], a.paquete in datos.favoritas, { fijar(a) }) { abrir(ctx, a, estado[a.paquete] == true) { scope.launch { snack.showSnackbar(it) } } } }
            } else {
                if (favoritas.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "g-favoritas") { Seccion("Favoritas", Modifier.padding(top = 6.dp)) }
                    items(favoritas, key = { "f-" + it.paquete }) { a ->
                        Ficha(a, estado[a.paquete] == true, iconos[a.paquete], versiones[a.paquete], true, { fijar(a) }) {
                            abrir(ctx, a, estado[a.paquete] == true) { scope.launch { snack.showSnackbar(it) } }
                        }
                    }
                }
                for ((grupo, lista) in Catalogo.porGrupo()) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "g-${grupo.name}") { Seccion(grupo.titulo, Modifier.padding(top = 6.dp)) }
                    items(lista, key = { it.paquete }) { a -> Ficha(a, estado[a.paquete] == true, iconos[a.paquete], versiones[a.paquete], a.paquete in datos.favoritas, { fijar(a) }) { abrir(ctx, a, estado[a.paquete] == true) { scope.launch { snack.showSnackbar(it) } } } }
                }
            }
        }
    }
}

private fun abrir(ctx: Context, a: AppHc, instalada: Boolean, aviso: (String) -> Unit) {
    if (!instalada) { aviso("${a.nombre} no está instalada en este celular"); return }
    val i = ctx.packageManager.getLaunchIntentForPackage(a.paquete)
    if (i == null) aviso("No se pudo abrir ${a.nombre}") else runCatching { ctx.startActivity(i) }.onFailure { aviso("No se pudo abrir ${a.nombre}") }
}

@Composable
private fun Ficha(a: AppHc, instalada: Boolean, icono: ImageBitmap?, version: String?, favorita: Boolean, alFijar: () -> Unit, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().alpha(if (instalada) 1f else 0.45f).presionable(onLongClick = alFijar, onClick = onClick)
            .semantics { customActions = listOf(CustomAccessibilityAction(if (favorita) "Quitar de favoritas" else "Fijar en favoritas") { alFijar(); true }) }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (icono != null) Image(icono, a.nombre, Modifier.size(60.dp).clip(RoundedCornerShape(16.dp)))
        else if (!instalada) HuecoVacio(a.nombre.removePrefix("HC ").ifBlank { a.nombre }.take(1))
        else Avatar(a.nombre.removePrefix("HC ").ifBlank { a.nombre }, 60.dp)
        Text((if (favorita) "★ " else "") + a.nombre, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (instalada && version != null) Text(version, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
        Text(
            if (instalada) a.detalle else "No instalada", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Lugar de una app que aún no está instalada: contorno punteado con su inicial. */
@Composable
private fun HuecoVacio(inicial: String) {
    val c = MaterialTheme.colorScheme.outline
    Box(
        Modifier.size(60.dp).drawBehind {
            drawRoundRect(c, cornerRadius = CornerRadius(16.dp.toPx()), style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))))
        },
        contentAlignment = Alignment.Center,
    ) { Text(inicial.uppercase(), style = MaterialTheme.typography.titleLarge, color = c) }
}
