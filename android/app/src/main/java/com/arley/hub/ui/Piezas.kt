package com.arley.hub.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Se encoge un poco al presionar (rebote suave). Sin animaciones en reposo. */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
fun Modifier.presionable(enabled: Boolean = true, onLongClick: (() -> Unit)? = null, onClick: () -> Unit): Modifier = composed {
    val fuente = remember { MutableInteractionSource() }
    val presionado by fuente.collectIsPressedAsState()
    val escala by animateFloatAsState(
        if (presionado) 0.96f else 1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium), label = "presion",
    )
    graphicsLayer { scaleX = escala; scaleY = escala }
        .combinedClickable(fuente, null, enabled = enabled, role = Role.Button, onLongClick = onLongClick, onClick = onClick)
}

/** Fondo de pantalla: color plano. */
fun Modifier.atmosfera(fondo: Color, @Suppress("UNUSED_PARAMETER") oscuro: Boolean): Modifier = drawBehind { drawRect(fondo) }

/**
 * Marco de toda pantalla: fondo con atmósfera, velos suaves bajo la barra de estado y la de navegación
 * (lo que se desplaza no se lee encima de los íconos del sistema) y avisos (snackbar).
 * [contenido] recibe el relleno que debe usar el contenido desplazable para quedar libre de las barras.
 */
@Composable
fun MarcoApp(snack: SnackbarHostState? = null, velo: Color? = null, contenido: @Composable (PaddingValues) -> Unit) {
    val cs = MaterialTheme.colorScheme
    val oscuro = LocalOscuro.current
    val base = velo ?: cs.background
    val arriba = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val abajo = maxOf(
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding(),
        with(LocalDensity.current) { WindowInsets.ime.getBottom(this).toDp() },
    )
    Box(Modifier.fillMaxSize().atmosfera(cs.background, oscuro)) {
        // Texto sin color propio: el de la superficie (si no, en modo oscuro sale negro sobre fondo oscuro).
        CompositionLocalProvider(LocalContentColor provides cs.onBackground) { contenido(PaddingValues(top = arriba, bottom = abajo)) }
        val solido = 0.55f
        Box(
            Modifier.align(Alignment.TopCenter).fillMaxWidth().height(arriba + 14.dp).background(
                Brush.verticalGradient(
                    0f to base.copy(alpha = 0.97f), solido to base.copy(alpha = 0.9f), 1f to Color.Transparent,
                )
            )
        )
        Box(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(abajo + 6.dp).background(
                Brush.verticalGradient(0f to Color.Transparent, 0.4f to base.copy(alpha = 0.85f), 1f to base.copy(alpha = 0.97f))
            )
        )
        if (snack != null) SnackbarHost(snack, Modifier.align(Alignment.BottomCenter).padding(bottom = abajo + 12.dp))
    }
}

/** Encabezado de pantalla: botón atrás opcional, título, subtítulo y acciones a la derecha. */
@Composable
fun Encabezado(
    titulo: String,
    subtitulo: String? = null,
    atras: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
    acciones: @Composable RowScope.() -> Unit = {},
) {
    Row(modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (atras != null) {
            IconButton(onClick = atras) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Volver") }
        } else Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(titulo, style = MaterialTheme.typography.headlineSmall, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
            if (subtitulo != null) Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        acciones()
    }
}

/** Tarjeta suave con borde fino. Si [onClick] no es null, se encoge al presionar. */
@Composable
fun Tarjeta(
    modifier: Modifier = Modifier,
    fondo: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    onClick: (() -> Unit)? = null,
    contenido: @Composable () -> Unit,
) {
    val forma = RoundedCornerShape(20.dp)
    val base = modifier.background(fondo, forma).border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), forma)
    Box(if (onClick != null) base.presionable(onClick = onClick) else base) { contenido() }
}

/** Botón principal con degradado de marca. */
@Composable
fun BotonPrincipal(
    texto: String,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val forma = RoundedCornerShape(50)
    Row(
        modifier
            .heightIn(min = 52.dp)
            .background(if (enabled) Marca.boton else Color(0x33808080), forma)
            .presionable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) { Icon(icono, null, Modifier.size(20.dp), tint = Color.White); Spacer(Modifier.width(8.dp)) }
        Text(texto, color = if (enabled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.titleMedium)
    }
}

/** Botón secundario: borde de marca, sin relleno. */
@Composable
fun BotonSecundario(texto: String, modifier: Modifier = Modifier, icono: ImageVector? = null, onClick: () -> Unit) {
    val forma = RoundedCornerShape(50)
    Row(
        modifier
            .heightIn(min = 48.dp)
            .border(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), forma)
            .presionable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icono != null) { Icon(icono, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(8.dp)) }
        Text(texto, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
    }
}

/** Botón redondo con ícono (acciones de barra). */
@Composable
fun BotonIcono(icono: ImageVector, descripcion: String, modifier: Modifier = Modifier, tinta: Color = MaterialTheme.colorScheme.onSurface, onClick: () -> Unit) {
    Box(
        modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(50)).presionable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icono, descripcion, Modifier.size(22.dp), tint = tinta) }
}

/** Etiqueta pequeña con color. */
@Composable
fun Pildora(texto: String, fondo: Color, color: Color, modifier: Modifier = Modifier) {
    Row(
        modifier.background(fondo, RoundedCornerShape(50)).padding(horizontal = 9.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) { Text(texto, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold, lineHeight = 14.sp, maxLines = 1) }
}

/** Chip de filtro: seleccionado = color de marca lleno; si no, borde suave. */
@Composable
fun ChipFiltro(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    Box(
        Modifier
            .presionable(onClick = onClick)
            .background(if (seleccionado) cs.primary else cs.surfaceContainerHigh, RoundedCornerShape(50))
            .border(1.dp, if (seleccionado) Color.Transparent else cs.outlineVariant, RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) { Text(texto, color = if (seleccionado) cs.onPrimary else cs.onSurface, style = MaterialTheme.typography.labelLarge) }
}

/** Campo de texto con el estilo de la familia HC. */
@Composable
fun Campo(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    modifier: Modifier = Modifier,
    numerico: Boolean = false,
    decimal: Boolean = false,
    unaLinea: Boolean = true,
    prefijo: String? = null,
    ayuda: String? = null,
) {
    OutlinedTextField(
        valor, alCambiar, modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = unaLinea,
        prefix = prefijo?.let { { Text(it) } },
        supportingText = ayuda?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = if (decimal) KeyboardType.Decimal else if (numerico) KeyboardType.Number else KeyboardType.Text),
        shape = RoundedCornerShape(14.dp),
    )
}

/** Estado vacío: ícono grande suave, título y explicación. */
@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, detalle: String, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icono, null, Modifier.size(44.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(16.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(detalle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
    }
}

/** Título de sección. */
@Composable
fun Seccion(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto, modifier.padding(horizontal = 4.dp, vertical = 6.dp),
        style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary,
    )
}

/** 25900 -> "$ 25.900" (pesos colombianos, puntos de miles). */
fun pesos(v: Long): String {
    val negativo = v < 0
    val s = kotlin.math.abs(v).toString().reversed().chunked(3).joinToString(".").reversed()
    return (if (negativo) "-$ " else "$ ") + s
}

/** Espacio para que el último elemento de una lista no quede bajo botones flotantes. */
val EspacioFinal: Dp = 96.dp
