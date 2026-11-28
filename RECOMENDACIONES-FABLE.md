# Recomendaciones de Fable: HC Hub

Revisión del 2026-11-23. No cambié código. Las recomendaciones comunes están en `../RECOMENDACIONES-FABLE.md`.

## Estado

- Versión 1.0.0 (código 1), 7 archivos Kotlin, 4 pruebas JVM.
- Pantalla de inicio de la familia: abre cada app con su ícono real y marca cuáles no están instaladas.
- El catálogo (`data/Catalogo.kt`) y los `<queries>` del manifiesto tienen las mismas 16 apps.

## Prioridad alta

1. **Dos listas que hay que mantener iguales a mano.** Cada app nueva exige editar `Catalogo.kt` **y** los `<queries>` del manifiesto; si falta en `<queries>`, Android 11 o más la oculta y el Hub la marca como «No instalada» aunque esté. Añadir una prueba JVM que lea el manifiesto y compare los paquetes con el catálogo, y hacer que `herramientas/nueva-app.py` agregue la app nueva en los dos lugares.
2. **Es la app ideal para probar primero** la actualización de dependencias (Compose, AGP, `targetSdk` 36): es la más pequeña y sirve de piloto para las demás.

## Prioridad media

- **Mostrar la versión instalada** de cada app (`PackageManager.getPackageInfo`), para saber de un vistazo si el celular tiene la última que compilaste.
- **Orden y favoritos:** fijar arriba las 4 apps más usadas.

## Ideas nuevas

- **Centro de respaldo:** un botón por app que abra su «Exportar copia» con un Intent explícito, y una lista de cuándo se respaldó cada una por última vez. Requiere que cada app tenga exportar (ver `../RECOMENDACIONES-FABLE.md`). No se puede hacer un respaldo central automático porque cada app firma con su propia llave.
- **Centro de avisos:** un acceso a la pantalla «Revisar avisos» de cada app con alarmas (Notas, Hábitos, Medicinas, Tiempo, Vencimientos).
- **Widget** con los íconos de las apps favoritas.
