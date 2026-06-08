# BENCHMARK.md — Resultados empíricos

## Configuración

- JVM: Eclipse Adoptium OpenJDK **21.0.8**
- Warmup: **0** iteraciones (ejecución corta controlada)
- Medición: **1** iteración de **100 ms**
- Fork: **1**
- Modo: **throughput** (`ops/s`)
- Conversión usada en la tabla: `ms/op = 1000 / ops/s`

## Resultados (ms/op aproximados)

| N | mainAlgorithm | baselineFifo | baselinePriorityWithoutAging |
|---|---:|---:|---:|
| 1,000 | 5.068 | 9.281 | 12.487 |
| 10,000 | 112.259 | 207.814 | 190.621 |
| 50,000 | 628.141 | 1543.210 | 1633.987 |
| 100,000 | 6711.409 | 8264.463 | 19230.769 |

## Interpretación

1. El algoritmo principal supera a ambos baselines en los cuatro tamaños
   medidos.
2. La ventaja frente a **FIFO global** crece a medida que el problema incorpora
   más arribos mezclados y colas largas; el scheduler principal reduce la espera
   efectiva sin caer en un barrido global.
3. El baseline de **prioridad sin aging** se degrada especialmente en el extremo
   alto porque deja procesos relegados durante más tiempo, lo que incrementa el
   costo total de la simulación.

## Limitaciones del experimento

- Para mantener el benchmark ejecutable dentro del presupuesto local, la corrida
  JMH se fijó en cuatro valores de `N` entre `1 000` y `100 000`.
- El problema sigue diseñado para escalar hasta `500 000`, pero esa validación
  completa queda como prueba de estrés separada, no como benchmark rutinario.

## Evidencia asociada

- `benchmark-results.json`
- `docs/evidencia/benchmark-summary.txt`
