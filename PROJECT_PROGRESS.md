# Keyboard — registro de avances

Última actualización: 2026-12-04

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

## Estado de revisión y validación
- Pull request #1: abierto; no fusionado.
- Título del PR actualizado a Keyboard.
- CodeRabbit: revisión anterior detectó cinco hallazgos; las correcciones se publicaron en `data-context-ai`. La revisión del head `be21159` encontró un hallazgo menor en completions nativas; corregido en commits posteriores. Nueva revisión del head corregido pendiente.
- Una ejecución anterior de PMD excedió el límite de 180 segundos; por tanto, ese análisis quedó incompleto. No hay ejecuciones de GitHub Actions asociadas al último head consultado; CI sigue sin verificar.
- El repositorio tiene `.github/workflows/ci.yml`, pero no se encontró una ejecución asociada al head consultado. CI/compilación Android y suite completa de pruebas: pendientes de verificar; no se registran como exitosas.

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
