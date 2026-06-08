# ADR-001 — Selección del algoritmo principal

## Estado

Aceptado — 2026-05-19

## Contexto

El sistema debe programar procesos concurrentes con prioridades, aging y métricas
de fairness. La solución debe seguir siendo determinista y escalable para cargas
altas.

## Opciones consideradas

### Opción A: FIFO global

- Complejidad:
  - inserción: `O(1)`
  - despacho: `O(1)`
- Ventajas:
  - simple y predecible
- Desventajas:
  - ignora prioridad
  - no modela aging

### Opción B: Prioridad simple sin aging

- Complejidad:
  - inserción por cola: `O(1)`
  - despacho: `O(1)`
- Ventajas:
  - respeta prioridad inicial
- Desventajas:
  - permite starvation sostenido

### Opción C: MLFQ dirigido por eventos (elegida)

- Complejidad:
  - despacho: `O(1)` sobre 4 colas
  - arribos/promociones: `O(log N)`
- Ventajas:
  - combina prioridad y recuperación por aging
  - evita escaneos O(N) por tick
- Desventajas:
  - más complejidad interna
  - requiere invalidación de promociones obsoletas

## Decisión

Se mantiene la opción **MLFQ dirigido por eventos** porque es la única que
atiende simultáneamente prioridad, fairness y costo de simulación razonable.

## Consecuencias

**Positivas**

- mejor balance entre throughput y starvation
- experimento repetible y benchmarkeable

**Negativas**

- más estados internos por proceso
- mayor costo de explicación y depuración que los baselines
