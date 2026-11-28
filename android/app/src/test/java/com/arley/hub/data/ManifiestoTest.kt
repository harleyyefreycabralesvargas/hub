package com.arley.hub.data

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

/**
 * Sin `<queries>` en el manifiesto, Android 11 o más oculta la app y el Hub la marca como «No instalada»
 * aunque lo esté. Esta prueba obliga a mantener las dos listas iguales.
 */
class ManifiestoTest {
    @Test fun el_manifiesto_declara_las_mismas_apps_que_el_catalogo() {
        // Gradle ejecuta las pruebas con el directorio del módulo (android/app) como carpeta actual.
        val manifiesto = listOf("src/main/AndroidManifest.xml", "app/src/main/AndroidManifest.xml").map(::File).first { it.isFile }.readText()
        val enManifiesto = Regex("""<package\s+android:name="([^"]+)"""").findAll(manifiesto).map { it.groupValues[1] }.toSortedSet()
        val enCatalogo = Catalogo.apps.map { it.paquete }.toSortedSet()
        assertEquals("Faltan o sobran paquetes en <queries>", enCatalogo, enManifiesto)
    }
}
