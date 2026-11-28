package com.arley.hub.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogoTest {
    @Test fun paquetes_unicos_y_de_la_familia() {
        val p = Catalogo.apps.map { it.paquete }
        assertEquals(p.size, p.toSet().size)
        assertTrue(p.all { it.startsWith("com.arley.") })
    }

    @Test fun no_incluye_antirrobo_ni_a_si_mismo() {
        assertTrue(Catalogo.apps.none { it.paquete == "com.arley.antirrobo" || it.paquete == "com.arley.hub" })
    }

    @Test fun cada_grupo_tiene_apps_y_todas_estan_agrupadas() {
        val g = Catalogo.porGrupo()
        assertEquals(Catalogo.apps.size, g.sumOf { it.second.size })
        assertTrue(g.all { it.second.isNotEmpty() })
    }

    @Test fun busca_sin_tildes() {
        assertEquals(listOf("HC Hábitos"), Catalogo.buscar("habitos").map { it.nombre })
        assertEquals(listOf("HC Vaca"), Catalogo.buscar("AMIGOS").map { it.nombre })
        assertEquals(Catalogo.apps.size, Catalogo.buscar("").size)
        assertTrue(Catalogo.buscar("zzz").isEmpty())
    }

    @Test fun fijar_y_quitar_favoritas() {
        val a = Catalogo.alternarFavorita(emptyList(), "com.arley.notas")
        val b = Catalogo.alternarFavorita(a, "com.arley.vaca")
        assertEquals(listOf("com.arley.notas", "com.arley.vaca"), b)
        assertEquals(listOf("com.arley.vaca"), Catalogo.alternarFavorita(b, "com.arley.notas"))
        assertEquals(b, Catalogo.alternarFavorita(b, "com.otra.cosa"))
    }

    @Test fun favoritas_en_orden_sin_repetir_y_sin_apps_desconocidas() {
        val l = Catalogo.favoritas(listOf("com.arley.vaca", "com.fantasma", "com.arley.notas", "com.arley.vaca"))
        assertEquals(listOf("HC Vaca", "HC Notas"), l.map { it.nombre })
    }

    @Test fun texto_de_version() {
        assertEquals("v1.4.18", Catalogo.textoVersion("1.4.18"))
        assertEquals("v2.0", Catalogo.textoVersion("v2.0"))
        assertEquals(null, Catalogo.textoVersion(null))
        assertEquals(null, Catalogo.textoVersion("  "))
    }

    @Test fun datos_viejos_sin_campos_se_leen() {
        val d = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }.decodeFromString(DatosHub.serializer(), "{}")
        assertTrue(d.favoritas.isEmpty())
    }
}
