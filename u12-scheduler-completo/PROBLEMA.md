# PROBLEMA.md — Especificación Formal

## Nombre del Problema

Scheduler concurrente por ticks con prioridades, aging y métricas verificables.

## Motivación

Los entornos de ejecución concurrente necesitan decidir con rapidez qué proceso
ejecutar a continuación sin sacrificar fairness. En este laboratorio se busca un
modelo reproducible que permita estudiar la tensión entre **prioridad**, **latencia**
y **evitación de starvation** con métricas observables.

## Entradas

- **Parámetro N**: número de procesos activos simultáneamente.
  - Tipo: entero positivo.
  - Rango de prueba: `1 000` a `500 000`.
  - Restricción: `N >= 1`.
- **Conjunto de procesos**:
  - `processId`: cadena no vacía y única.
  - `initialPriority`: valor del enum `P1..P4`.
  - `arrivalTick`: entero `>= 0`.
  - `burstTicks`: entero `> 0`.
- **Configuración**:
  - `quantumTicks`: entero `> 0`.
  - `throughputWindowTicks`: entero `> 0`.

## Precondiciones

- **Pre1**: la instancia del problema no puede ser nula.
- **Pre2**: la lista de procesos no puede estar vacía.
- **Pre3**: todos los `processId` deben ser no vacíos.
- **Pre4**: ningún `arrivalTick` puede ser negativo.
- **Pre5**: todo `burstTicks` debe ser mayor que cero.
- **Pre6**: `quantumTicks` y `throughputWindowTicks` deben ser positivos.

## Postcondiciones

- **Post1**: todo proceso admitido termina exactamente una vez.
- **Post2**: la línea de tiempo contiene únicamente segmentos de ejecución válidos
  con duración positiva.
- **Post3**: el throughput global y el throughput por ventana se calculan a partir
  de la misma simulación determinista.
- **Post4**: el tiempo de espera total de cada proceso es mayor o igual que cero.
- **Post5**: la tasa de starvation es la proporción de procesos cuya espera continua
  superó su umbral derivado de la prioridad inicial.

## Invariantes

- **Inv1**: un proceso está en un único estado a la vez: `NEW`, `READY`, `RUNNING`
  o `COMPLETED`.
- **Inv2**: dentro de una misma cola de prioridad, el orden de despacho es FIFO.
- **Inv3**: las promociones por aging nunca suben más de un nivel por evento.
- **Inv4**: si un proceso agota su quantum y no termina, vuelve a ready en una cola
  de prioridad igual o inferior a la anterior.
- **Inv5**: las métricas acumuladas (`waiting`, `throughput`, `starvation`) nunca son
  negativas.

## Casos Borde Identificados

- **Caso 1**: instancia nula → el servicio retorna `Result.err`.
- **Caso 2**: lista vacía → el servicio retorna `Result.err`.
- **Caso 3**: `N = 1` → un solo proceso debe completar sin promoción ni starvation.
- **Caso 4**: todos los procesos llegan en el tick `0` → el scheduler decide por
  prioridad efectiva y FIFO intracola.
- **Caso 5**: todos los procesos tienen la misma prioridad → el sistema conserva
  FIFO y solo cambia de cola por consumo de quantum.
- **Caso 6**: proceso largo de CPU + proceso de prioridad baja → el mecanismo de
  aging debe poder promover al proceso relegado.
- **Caso 7**: carga máxima prevista (`N = 500 000`) → el diseño evita barridos O(N)
  por tick y concentra la dinámica temporal en una cola de eventos O(log N).

## Restricción de Escala

El sistema debe soportar simulaciones con hasta **500 000** procesos activos
manteniendo selección del siguiente proceso en tiempo constante respecto al número
fijo de niveles y operaciones de arribos/promociones en **O(log N)** mediante una
cola de prioridad de eventos.
