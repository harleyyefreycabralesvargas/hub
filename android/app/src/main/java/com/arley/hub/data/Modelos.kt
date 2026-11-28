package com.arley.hub.data

import kotlinx.serialization.Serializable

/** Lo único que guarda el Hub: los paquetes de las apps que fijaste como favoritas (en el orden en que las fijaste). */
@Serializable
data class DatosHub(val favoritas: List<String> = emptyList())
