# ADR-002 — Graceful degradation en cadena para catálogo de productos

## Estado

Aceptado — 2026-05-19

## Contexto

La consulta de productos depende de una base de datos primaria, pero el sistema
debe seguir respondiendo incluso cuando esa dependencia falle. El laboratorio pide
degradación elegante, no caída total.

## Opciones consideradas

### Opción A: Fallar inmediatamente si la DB no responde

- Ventajas:
  - comportamiento simple
  - evita devolver datos potencialmente desactualizados
- Desventajas:
  - mala disponibilidad
  - cualquier caída de la DB rompe el servicio completo

### Opción B: Caché como única alternativa

- Ventajas:
  - mejora disponibilidad respecto a la DB
  - implementación moderada
- Desventajas:
  - si la caché también falla, el sistema vuelve a quedar inutilizable
  - no hay último nivel de emergencia

### Opción C: DB primaria → caché → catálogo estático (elegida)

- Ventajas:
  - mantiene servicio degradado incluso ante doble fallo
  - explicita en código cada salto de disponibilidad
  - permite instrumentar logs por nivel
- Desventajas:
  - el catálogo estático puede estar desactualizado
  - el servicio debe aceptar el trade-off entre precisión y continuidad

## Decisión

Se implementa una cadena de degradación en tres niveles:

1. base de datos primaria;
2. caché;
3. catálogo estático de emergencia.

## Consecuencias

**Positivas**

- El sistema conserva funcionalidad de lectura bajo fallos parciales.
- Los tests pueden demostrar cada transición de fallback de manera aislada.

**Negativas**

- El último nivel prioriza continuidad sobre frescura de la información.
- La observabilidad depende de logs correctos; sin ellos, el sistema podría
  degradarse silenciosamente.
