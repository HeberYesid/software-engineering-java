# ADR-001 — Selección del algoritmo principal

## Estado

Aceptado — 2026-05-19

## Contexto

El problema requiere despachar procesos por prioridad efectiva, soportar arribos
mixtos y evitar starvation mediante aging. La escala del laboratorio llega a
`N = 500 000`, por lo que no es aceptable una estrategia que recorra toda la carga
en cada tick.

## Opciones consideradas

### Opción A: Cola FIFO global sin prioridades

- Complejidad:
  - inserción: `O(1)`
  - extracción: `O(1)`
- Ventajas:
  - implementación trivial
  - fairness simple de razonar
- Desventajas:
  - ignora prioridades del dominio
  - no permite estudiar aging real
  - degrada la latencia de tareas urgentes

### Opción B: Scheduler por prioridad simple sin aging

- Complejidad:
  - inserción en cola por prioridad: `O(1)`
  - selección: `O(1)` con número fijo de colas
- Ventajas:
  - respeta prioridades
  - implementación compacta
- Desventajas:
  - puede dejar procesos de colas bajas esperando indefinidamente
  - la métrica de starvation sería alta en cargas sesgadas

### Opción C: Multi-Level Feedback Queue dirigido por eventos (elegida)

- Complejidad:
  - selección del siguiente proceso: `O(1)` con 4 colas
  - arribos y promociones: `O(log N)` por `PriorityQueue`
- Ventajas:
  - respeta prioridades iniciales
  - soporta aging sin escanear todos los procesos por tick
  - permite medir throughput, waiting time y starvation en una simulación determinista
- Desventajas:
  - la lógica de eventos y versiones internas es más compleja que un baseline
  - exige documentación más rigurosa para explicar promociones obsoletas

## Decisión

Se elige la **Opción C** porque satisface simultáneamente las restricciones del
problema: prioridad, fairness, escala y verificabilidad. La cola FIFO global no
representa el dominio; el scheduler por prioridad sin aging representa el dominio,
pero no corrige starvation. El MLFQ con eventos conserva eficiencia y agrega la
política de recuperación que el laboratorio exige.

## Consecuencias

**Positivas**

- El sistema evita barridos O(N) para aplicar aging.
- Los benchmarks pueden comparar justamente contra dos baselines.
- La simulación es determinista y repetible.

**Negativas**

- El núcleo necesita invalidación por versión para descartar promociones obsoletas.
- La depuración es menos trivial que en una cola FIFO monolítica.
- El análisis del timeline requiere explicar no solo qué se ejecutó, sino por qué
  cambió de cola.
