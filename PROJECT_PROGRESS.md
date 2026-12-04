# Keyboard — registro de avances

Última actualización: 2026-12-04

## Identidad del proyecto
- Nombre del proyecto: **Keyboard**.
- Se deja de utilizar **DATA** como nombre o identidad del proyecto.
- Repositorio: https://github.com/Aless-sz/Teclado
- Rama de trabajo actual: `data-context-ai` (nombre técnico heredado; pendiente de renombrar si se decide hacerlo).
- Pull request: https://github.com/Aless-sz/Teclado/pull/1

## Objetivo de la etapa actual
Integrar sugerencias contextuales opcionales en el teclado Android, usando únicamente contexto obtenido mediante una acción explícita del usuario. La integración debe respetar campos sensibles, modo incógnito, límites de retención y el motor de predicción existente.

## Avances confirmados
- [x] Se creó `DataContextPredictor` para dar prioridad a candidatos presentes en el contexto suministrado.
- [x] El contexto tiene una caducidad máxima de 30 segundos.
- [x] Se limita el texto procesado y se filtran patrones comunes de correo, teléfono y secretos etiquetados.
- [x] El contexto solo se acepta cuando corresponde a la misma aplicación del campo activo.
- [x] Se excluyen campos secretos e incógnito.
- [x] El servicio limpia el contexto al finalizar el campo, cambiar de aplicación o entrar en modos protegidos.
- [x] Hay pruebas unitarias del predictor para orden, normalización, caducidad, filtrado y listas vacías.
- [x] El motor aplica el reordenamiento contextual a distintas rutas de sugerencias sin cambiar la pertenencia de candidatos.

## Estado de revisión y validación
- Pull request #1: abierto; no fusionado.
- CodeRabbit: se solicitó una nueva revisión. La última respuesta consultada confirmó que la revisión fue activada; todavía no se ha confirmado un informe final completo.
- Una ejecución anterior de PMD excedió el límite de 180 segundos; por tanto, ese análisis quedó incompleto.
- CI/compilación Android y suite completa de pruebas: pendientes de verificar. No se registran como exitosas hasta contar con resultados comprobables.

## Próximos pasos
1. Obtener el resultado final de CodeRabbit y revisar cada hallazgo.
2. Ejecutar compilación Android y pruebas unitarias relevantes.
3. Corregir problemas confirmados y añadir pruebas de regresión cuando corresponda.
4. Revisar privacidad, limpieza del ciclo de vida y rendimiento.
5. Actualizar este archivo después de cada avance verificable.
6. No fusionar el PR hasta completar las verificaciones.

## Criterio de registro
Anotar solo cambios realizados y resultados observados. Diferenciar siempre entre pendiente, ejecutado y aprobado; nunca marcar una prueba como exitosa sin evidencia.
