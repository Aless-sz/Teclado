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

## Estado de revisión y validación
- Pull request #1: abierto; no fusionado.
- Título del PR actualizado a Keyboard.
- CodeRabbit: se solicitó una nueva revisión. La última respuesta consultada confirmó que la revisión fue activada; todavía no se ha confirmado un informe final completo.
- Una ejecución anterior de PMD excedió el límite de 180 segundos; por tanto, ese análisis quedó incompleto.
- CI/compilación Android y suite completa de pruebas: pendientes de verificar. No se registran como exitosas hasta contar con resultados comprobables.

## Próximos pasos
1. Obtener el resultado final de CodeRabbit y revisar cada hallazgo.
2. Renombrar la rama de trabajo heredada y comprobar las referencias restantes de nomenclatura.
3. Ejecutar compilación Android y pruebas unitarias relevantes.
4. Corregir problemas confirmados y añadir pruebas de regresión cuando corresponda.
5. Revisar privacidad, limpieza del ciclo de vida y rendimiento.
6. Actualizar este archivo después de cada avance verificable.
7. No fusionar el PR hasta completar las verificaciones.

## Criterio de registro
Anotar solo cambios realizados y resultados observados. Diferenciar siempre entre pendiente, ejecutado y aprobado; nunca marcar una prueba como exitosa sin evidencia.
