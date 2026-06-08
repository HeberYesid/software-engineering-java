# ADR-002 — Selección de la estructura de datos central

## Estado

Aceptado — 2026-05-19

## Contexto

El cuello de botella del problema no está solo en despachar procesos, sino en
gestionar **arribos futuros** y **promociones por aging** sin recorrer toda la
colección de procesos waiting. Además, el orden dentro de cada prioridad debe ser
FIFO.

## Opciones consideradas

### Opción A: `LinkedList` global con recálculo por tick

- Operaciones críticas:
  - insertar proceso: `O(1)`
  - encontrar siguiente ejecutable: `O(N)`
  - aplicar aging: `O(N)` por tick
- Ventajas:
  - muy fácil de programar
- Desventajas:
  - el aging obliga a revisar toda la lista
  - el costo por tick crece linealmente
  - no escala a `N = 500 000`

### Opción B: `PriorityQueue` única de procesos listos

- Operaciones críticas:
  - insertar: `O(log N)`
  - extraer mejor candidato: `O(log N)`
  - actualizar prioridad efectiva: requiere reinsertar
- Ventajas:
  - interfaz estándar de la JDK
  - orden total explícito
- Desventajas:
  - mezclar aging, FIFO y promociones por niveles obliga a mutar/reinsertar mucho
  - FIFO intracola se vuelve más difícil de preservar con claridad

### Opción C: `ArrayDeque` por nivel + `PriorityQueue` de eventos (elegida)

- Operaciones críticas:
  - insertar en cola ready: `O(1)`
  - extraer siguiente proceso: `O(1)` sobre 4 colas
  - insertar/extraer evento: `O(log N)`
- Ventajas:
  - FIFO natural dentro de cada nivel
  - aging modelado como eventos, no como escaneo
  - implementación estándar de la JDK (`ArrayDeque`, `PriorityQueue`)
- Desventajas:
  - requiere invalidar entradas obsoletas mediante versión
  - introduce dos estructuras coordinadas en lugar de una sola

## Decisión

Se elige la combinación **`ArrayDeque` por prioridad + `PriorityQueue` de eventos**
porque separa dos responsabilidades distintas:

1. **ready scheduling** con orden FIFO por nivel;
2. **dinámica temporal** de arribos y promociones con costo `O(log N)`.

Esta separación simplifica el razonamiento del algoritmo y evita que el aging
convierta cada tick en un recorrido lineal.

## Consecuencias

**Positivas**

- El costo de insertar/extractar en ready es constante.
- La implementación usa estructuras estándar de la JDK y no necesita heap propio.
- El historial de promociones queda trazable en el timeline y en los contadores del
  proceso.

**Negativas**

- Hay que tolerar entradas “stale” en las colas y descartarlas al hacer poll.
- El consumo de memoria sube ligeramente porque eventos y entradas FIFO pueden
  coexistir hasta invalidarse.
