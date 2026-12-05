# Keyboard — registro de avances

Última actualización: 2026-12-05

## Identidad del proyecto
- Nombre oficial del proyecto: **Keyboard**.
- No se utilizará DATA como nombre, marca ni identidad del proyecto.
- Repositorio: https://github.com/Aless-sz/Teclado
- Rama de trabajo actual: `data-context-ai` (nombre técnico heredado; pendiente de renombrar).
- Pull request: https://github.com/Aless-sz/Teclado/pull/1

## Objetivo de la etapa actual
Integrar sugerencias contextuales opcionales en el teclado Android, usando únicamente contexto obtenido mediante una acción explícita del usuario. La integración debe respetar campos sensibles, modo incógnito, límites de retención y el motor de predicción existente.

## Avances confirmados
- [x] Se renombró el predictor interno a `KeyboardContextPredictor`; se actualizaron sus importaciones, usos y prueba unitaria.
- [x] El contexto tiene una caducidad máxima de 30 segundos.
- [x] Se limita el texto procesado y se filtran patrones comunes de correo, teléfono y secretos etiquetados.
- [x] El contexto solo se acepta cuando corresponde a la misma aplicación del campo activo.
- [x] Se excluyen campos secretos e incógnito.
- [x] El servicio limpia el contexto al finalizar el campo, cambiar de aplicación o entrar en modos protegidos.
- [x] Hay pruebas unitarias del predictor para orden, normalización, caducidad, filtrado y listas vacías.
- [x] El motor aplica el reordenamiento contextual a distintas rutas de sugerencias sin cambiar la pertenencia de candidatos.

## Cambios de esta actualización
- [x] Renombrados `KeyboardContextPredictor.kt` y `KeyboardContextPredictorTest.kt`; no quedan identificadores de producto heredados en el flujo contextual.
- [x] Renombrados los miembros y métodos del flujo contextual a `keyboardContext*` / `applyKeyboardContext` / `clearKeyboardContext` / `rememberKeyboardContext`.
- [ ] Compilación y pruebas pendientes; estos cambios de nombres no se consideran validados hasta ejecutar CI.

## Correcciones aplicadas tras la revisión de CodeRabbit
- [x] Corregida la llamada a `nativeCompletions`: ahora recibe `previousWord` y el límite en el orden requerido.
- [x] El reordenamiento contextual conserva los chips fijos de las tiras fonéticas y la primera sugerencia que confirma la barra espaciadora.
- [x] El reordenamiento contextual del flujo de escritura normal se ejecuta antes de las protecciones de palabras conocidas y posiciones de corrección.
- [x] Las lecturas asíncronas de Ask AI quedan ligadas a la generación de la sesión de entrada; se descartan resultados de campos anteriores y lecturas superadas por otra solicitud.
- [x] La revisión más reciente de CodeRabbit detectó que el reordenamiento contextual podía mover una completion nativa por delante del texto compuesto que confirma la barra espaciadora; se fijó la primera posición y se añadió una prueba de regresión para Bengali.
- [ ] Falta ejecutar compilación, pruebas unitarias y solicitar una nueva revisión de CodeRabbit después de la corrección de completions nativas.

## Correcciones adicionales tras la revisión manual del 2026-12-05
- [x] La redacción de secretos etiquetados ahora elimina valores completos entre comillas (incluidas comas y punto y coma) antes del filtro de valores sin comillas; se añadió una prueba de regresión.
- [x] La elegibilidad de privacidad para reutilizar contexto se captura al iniciar la lectura de pantalla y se vuelve a comprobar al publicarla; el adjunto original de Ask AI sigue siendo independiente.
- [x] El contexto no interviene en la decodificación automática de teclados con teclas compartidas; se añadió un parámetro explícito para desactivar el reordenamiento en ese camino.
- [x] La expiración o revocación cancela trabajos de sugerencias/resolución pendientes, invalida la resolución de commit y reconstruye la tira sin contexto.
- [x] Se conserva el chip alternativo en su posición fija en las tiras fonéticas mixtas y el primer candidato que confirma la composición.
- [x] Las palabras conocidas ya completas se fijan delante de los seguidores arrastrados antes del reordenamiento contextual.
- [x] Con un snapshot vigente, se amplía el pool de candidatos de palabras escritas, completions nativas y siguiente palabra antes de aplicar el límite visible. Sin contexto vigente se conserva el tamaño anterior del pool.
- [x] Se añadieron pruebas para secretos entrecomillados, palabra conocida frente a follower y promoción de siguiente palabra fuera del pool original.
- [ ] Las pruebas añadidas y la compilación Kotlin/Android todavía no se han ejecutado; requieren CI o un entorno Gradle/Android.

## Estado de revisión y validación
- Pull request #1: abierto; no fusionado.
- Título del PR actualizado a Keyboard.
- CodeRabbit revisó el head `00e4f550` el 2026-12-05 y señaló problemas de ranking, privacidad, expiración y efectos sobre decodificación automática. Se aplicaron correcciones adicionales en commits posteriores; falta revisar el nuevo head.
- Una ejecución anterior de PMD excedió el límite de 180 segundos; por tanto, ese análisis quedó incompleto. Para el head consultado `8dcfa5f`, GitHub Actions no registraba ejecuciones ni estados de CI; los commits posteriores también requieren una nueva consulta. CI sigue sin verificar.
- El repositorio tiene `.github/workflows/ci.yml`, pero no se encontró una ejecución asociada al head consultado. CI/compilación Android y suite completa de pruebas: pendientes de verificar; no se registran como exitosas.

## Verificación de `cb931e8a` (5 de diciembre de 2026)

- El commit incorpora `main` en `data-context-ai`. En el código se verificaron el orden de limpieza de secretos, el tamaño del pool para límites superiores a 24, la promoción de palabras conocidas condicionada a contexto vigente y la actualización de la tira tras una lectura fallida o sin servicio.
- Se compilaron el predictor y su clase de pruebas directamente con Kotlin/JVM. JUnit ejecutó las ocho pruebas de `KeyboardContextPredictorTest` y pasaron las ocho, incluida la que comprueba que no queda parte del secreto en el texto visible ni en la conversación reciente.
- El motor nativo se verificó con `cargo test --offline --release --manifest-path native/wm-engine/Cargo.toml`. Pasaron 642 pruebas y quedaron 5 ignoradas.
- Gradle 9.8.2 compiló la lógica de construcción. La ejecución de `unitTests assembleIntlDebug -Pwmkb.skipBenchmarks=true` terminó al resolver el SDK requerido por `:app:testIntlDebugUnitTest`: falta la aceptación de la licencia de Android SDK Platform 37.0 en este entorno.
- Las pruebas de integración de `SuggestionEngine`, el comportamiento del servicio Android y la compilación de la APK requieren validación adicional. GitHub Actions mostraba cero ejecuciones del flujo CI al revisar este commit. Los cuatro hilos de CodeRabbit seguían abiertos.

## Próximos pasos
1. Obtener el resultado final de CodeRabbit y revisar cada hallazgo.
2. Renombrar la rama de trabajo heredada `data-context-ai` cuando pueda actualizarse el destino del PR sin perder su historial ni revisión.
3. Ejecutar compilación Android y pruebas unitarias relevantes.
4. Corregir problemas confirmados y añadir pruebas de regresión cuando corresponda.
5. Revisar privacidad, limpieza del ciclo de vida y rendimiento.
6. Actualizar este archivo después de cada avance verificable.
7. No fusionar el PR hasta completar las verificaciones.

## Criterio de registro
Anotar solo cambios realizados y resultados observados. Diferenciar siempre entre pendiente, ejecutado y aprobado; nunca marcar una prueba como exitosa sin evidencia.

## Correcciones tras revisión de CodeRabbit (2026-12-05)

- [x] El motor conserva el límite original de candidatos cuando no hay contexto predictivo vigente; solo amplía el pool cuando existe contexto explícito y vigente.
- [x] Las predicciones de siguiente palabra promovidas por contexto se vuelven a ordenar al reconstruir los seguidores tras escribir la primera letra.
- [x] La reparación de apóstrofo que el espacio confirma se protege antes de la palabra escrita cuando ambas compiten bajo contexto.
- [x] La tira fonética separa la profundidad del pool de ranking del límite real de chips visibles, para que el chip nativo alternativo no quede fuera del corte final.
- [x] La acción explícita Ask AI tiene una generación independiente del ciclo de vida del contexto predictivo. Un cambio de campo invalida el adjunto anterior, pero no cancela la apertura de la hoja solicitada.
- [x] El adjunto de Ask AI ya no hereda la restricción de coincidencia del paquete de la aplicación que se usa para habilitar el contexto predictivo; los controles de incógnito y de sesión siguen aplicándose y el predictor conserva sus comprobaciones estrictas.
- [x] Smart Hit Detection calcula su distribución de siguiente letra desde una lista independiente del contexto de pantalla, para que el texto leído no cambie qué tecla vecina selecciona el toque.
- [x] Se añadieron pruebas de regresión para seguidores promovidos por contexto al comenzar a escribir y para la prioridad de la reparación con apóstrofo.
- [ ] No se ha ejecutado todavía la suite Kotlin/Android ni la compilación APK en esta ronda.
- [ ] No hay ejecuciones de GitHub Actions asociadas al head actual consultado (f972030dac7c9025afee05d9aa24ebd034c5a5ab); CI sigue pendiente, no aprobado.
- [ ] Falta solicitar y revisar una nueva pasada de CodeRabbit sobre el head corregido, y ejecutar las pruebas en un entorno con el SDK Android configurado.
- Pull request #1 continúa abierto y sin fusionar. No se han integrado cambios en main ni en el repositorio original del desarrollador.

Commits de esta ronda:
- 5d6bd79b34d67f5886bc2dff22759bab95b34428 — límites de pool, tira fonética, seguidores y orden de commit.
- 114e4b2dee77965ae4c5ca1589cf85aff22d72eb — pruebas para seguidores contextuales y reparación con apóstrofo.
- 695cbe6755449eebb9b83cefd8ad0f08885c28f7 — Ask AI independiente y Smart Hit Detection sin contexto de pantalla.
- f972030dac7c9025afee05d9aa24ebd034c5a5ab — ciclo de vida de solicitud Ask AI separado de la invalidación del contexto.
- [x] La limpieza del contexto ahora detecta si canceló trabajo de sugerencias/resolución pendiente y reconstruye la tira aunque antes no existiera un snapshot contextual.
- [ ] Las pruebas y CI continúan pendientes de ejecución en un entorno Android configurado.
- ae0f250471452413ff84768c321456197bbaa917 — reconstrucción de sugerencias después de cancelar trabajo pendiente.

## Corrección de privacidad adicional (2026-12-05)

- [x] La elegibilidad para reutilizar el texto leído se captura antes de iniciar la lectura asíncrona de Ask AI; un campo secreto o configurado como privado no puede empezar una captura predictiva elegible.
- [x] Cada limpieza de contexto invalida las lecturas predictivas pendientes. Si el teclado entra en un modo protegido durante la lectura, salir de ese modo antes de que la lectura termine no vuelve elegible esa solicitud.
- [x] El observador de privacidad también incluye la regla de incógnito específica de la aplicación activa.
- [x] La ruta de adjunto explícito de Ask AI permanece separada: los controles adicionales solo gobiernan la reutilización del texto en sugerencias.
- [ ] Las pruebas Kotlin/Android y la compilación APK siguen pendientes de ejecución; no se marcan como aprobadas hasta que CI publique resultados.
- [ ] Falta una nueva revisión de CodeRabbit sobre el head actualizado.

Commit:
- 4fff0519a33df8f1731ede793d6db1a768e665d9 — invalida el contexto predictivo de lecturas Ask AI que cruzan modos protegidos.
- [x] El inicio de un nuevo campo también elimina cualquier snapshot anterior cuando la aplicación de destino está configurada como privada, incluso si Android marca el cambio como un reinicio del mismo editor.

Commit:
- fc72f5390d7ac8c5704b37863c655a15b27d1519 — limpia el contexto al entrar en una aplicación configurada como privada.
- [x] La elegibilidad predictiva rechaza también el estado seguro del editor (`secureField`), además de comprobar tipo de campo, incógnito global y privado por aplicación.

Commit:
- 9f0c7845d75d4006d8d404602a359a69fa51a293 — refuerza el filtro de elegibilidad con el estado seguro del editor.
