# ADR-002 — Selección de la estructura de datos central

## Estado

Aceptado — 2026-05-19

## Contexto

La carga mezcla procesos listos con arribos futuros y promociones por aging. La
estructura central debe mantener FIFO intracola y, al mismo tiempo, despachar
eventos temporales eficientemente.

## Opciones consideradas

### Opción A: Lista enlazada única

- inserción: `O(1)`
- aging: `O(N)` por tick
- rechazo:
  - no escala
  - mezcla demasiadas responsabilidades

### Opción B: `PriorityQueue` única de procesos

- inserción/extracción: `O(log N)`
- rechazo:
  - complica FIFO intracola
  - obliga a reinsertar continuamente al cambiar prioridad efectiva

### Opción C: `ArrayDeque` por nivel + `PriorityQueue` de eventos (elegida)

- ready FIFO: `O(1)`
- eventos: `O(log N)`
- aceptación:
  - conserva FIFO
  - aging sin escaneo global

## Decisión

Se mantiene la estructura híbrida porque separa claramente **colas ready** y
**dinámica temporal**.

## Consecuencias

**Positivas**

- operaciones críticas simples de razonar
- uso de implementaciones estándar de la JDK

**Negativas**

- aparecen entradas stale que deben descartarse al hacer poll
- crece levemente la huella de memoria
