# Informe Técnico — Scheduler concurrente por ticks con aging

## Portada

- Proyecto: U12 Post-Contenido 2
- Repositorio: algorithms-daza-post2-u12
- Autor: Heber Yesid Daza
- Fecha: 2026-05-19

---

## Sección 1. Descripción del problema

### 1.1 Planteamiento

El proyecto modela un entorno de ejecución concurrente en el que múltiples
procesos compiten por CPU. Cada proceso llega al sistema con una prioridad
inicial, un instante de arribo y una duración total de trabajo expresada en
ticks. El scheduler debe decidir qué proceso ejecuta a continuación, respetar la
política de prioridad, impedir starvation y producir métricas verificables.

### 1.2 Motivación

En sistemas con prioridades, el problema clásico aparece rápido: si siempre se
atiende primero a las tareas urgentes, las tareas relegadas pueden esperar más de
lo tolerable. En otras palabras, la corrección funcional no basta; hace falta una
política de fairness. Por eso se eligió un modelo de tiempo simulado por ticks,
capaz de reproducir escenarios y medir de forma determinista el costo de cada
decisión.

### 1.3 Entradas del sistema

- `processId`: identificador no vacío y único
- `initialPriority`: `P1`, `P2`, `P3`, `P4`
- `arrivalTick`: entero mayor o igual que cero
- `burstTicks`: entero mayor que cero
- `quantumTicks`: entero positivo
- `throughputWindowTicks`: entero positivo

### 1.4 Precondiciones

- la instancia del problema no es nula
- la lista de procesos no es vacía
- no existen bursts no positivos
- no existen ticks de arribo negativos

### 1.5 Postcondiciones

- cada proceso admitido termina exactamente una vez
- los tiempos de espera acumulados no son negativos
- el reporte contiene timeline, resúmenes por proceso y métricas agregadas

### 1.6 Invariantes

- un proceso solo puede estar en `NEW`, `READY`, `RUNNING` o `COMPLETED`
- dentro de cada cola se conserva FIFO
- la promoción por aging nunca sube más de un nivel por evento
- la degradación por consumo de quantum baja a lo sumo un nivel por turno

### 1.7 Casos borde

- carga vacía
- un solo proceso
- todos los procesos llegan en el tick 0
- todos los procesos tienen misma prioridad
- carga con procesos largos y proceso de baja prioridad susceptible a starvation

### 1.8 Restricción de escala

El diseño apunta a soportar hasta `N = 500 000` procesos activos simultáneamente.
La selección del siguiente proceso se resuelve sobre un conjunto fijo de 4 colas,
mientras que la dinámica temporal se delega a una cola de prioridad de eventos.

---

## Sección 2. Análisis de complejidad

### 2.1 Alternativas consideradas

#### FIFO global

- inserción `O(1)`
- despacho `O(1)`
- sin modelado de prioridades

#### Prioridad sin aging

- inserción por cola `O(1)`
- despacho `O(1)`
- starvation potencialmente alta

#### MLFQ dirigido por eventos

- despacho sobre 4 colas `O(1)`
- promoción/arribo `O(log N)`
- fairness controlada por aging

### 2.2 Justificación de la opción elegida

La solución elegida evita el error típico de “optimizar el despacho y olvidar el
envejecimiento”. Un scheduler puede tener extracción rápida y aun así ser malo si
necesita barrer todos los procesos en espera cada tick. El uso de eventos
programados desplaza ese costo a una estructura `PriorityQueue`, con complejidad
`O(log N)` por promoción o arribo.

### 2.3 Complejidad del algoritmo principal

- selección del siguiente proceso: `O(1)` respecto al número fijo de colas
- inserción en ready queue: `O(1)`
- inserción/extracción de eventos: `O(log N)`
- memoria: `O(N)`

### 2.4 Tabla comparativa

| Estrategia | Despacho | Aging | Riesgo de starvation |
|---|---:|---:|---|
| FIFO global | O(1) | No aplica | Alto para tareas urgentes |
| Prioridad sin aging | O(1) | No | Alto para colas bajas |
| MLFQ con eventos | O(1) + O(log N) eventos | Sí | Controlado |

---

## Sección 3. Diseño del sistema

### 3.1 Estructura de paquetes

- `domain/model`
- `domain/service`
- `shared`
- `infrastructure/application`
- `infrastructure/io`
- `benchmark`

### 3.2 Diagrama de componentes (ASCII)

```text
JSON input -> JsonSimulationRequestReader -> ProblemInstance
                                              |
                                              v
                                   SchedulerEngine (puerto)
                                              |
                           +------------------+------------------+
                           |                                     |
                           v                                     v
             SchedulerSimulationService             Baselines JMH (comparación)
                           |
                           v
                    SchedulerReport
                           |
                           v
             JsonSchedulerReportWriter -> JSON output
```

### 3.3 Patrones aplicados

- **Port/Adapter**: `SchedulerEngine` desacopla infraestructura del motor
- **Snapshot evolutivo**: U12Post2 reutiliza el núcleo validado en U12Post1
- **Baselines explícitos**: dos implementaciones alternativas para contraste

### 3.4 Capa de infraestructura

La infraestructura se limitó deliberadamente a lo esencial:

- lector JSON de instancia
- escritor JSON de resultados
- aplicación batch orquestadora

No se añadió red, base de datos ni CLI compleja porque el foco académico está en
la calidad del núcleo y en la evidencia empírica.

---

## Sección 4. ADRs

### 4.1 ADR-001 — algoritmo principal

Se eligió MLFQ dirigido por eventos frente a FIFO global y prioridad simple sin
aging. La razón clave fue compatibilizar prioridad y fairness con costo razonable.

### 4.2 ADR-002 — estructura de datos central

Se eligió `ArrayDeque` por cola y `PriorityQueue` para eventos. La combinación
separa las responsabilidades ready scheduling / dinámica temporal.

### 4.3 ADR-003 — infraestructura

Se eligió entrada/salida JSON con una aplicación batch mínima. Esto permite
persistir resultados legibles sin acoplar la infraestructura a detalles internos
del algoritmo.

### 4.4 Consecuencias negativas aceptadas

- mayor complejidad interna por invalidación de eventos stale
- más código de soporte que en un baseline monolítico
- benchmark y PIT requieren configuración específica

---

## Sección 5. Resultados experimentales

### 5.1 Configuración JMH

- warmup: 0 iteraciones
- medición: 1 iteración de 100 ms
- fork: 1
- tamaños: 1 000, 10 000, 50 000, 100 000

### 5.2 Tabla de benchmark

| N | Main (ms/op) | FIFO (ms/op) | Priority sin aging (ms/op) |
|---|---:|---:|---:|
| 1,000 | 5.07 | 9.28 | 12.49 |
| 10,000 | 112.26 | 207.81 | 190.62 |
| 50,000 | 628.30 | 1542.65 | 1634.92 |
| 100,000 | 6715.39 | 8243.10 | 19359.90 |

### 5.3 Lectura de la curva

El algoritmo principal supera a ambos baselines en todo el rango medido. La
diferencia no es solo constante; crece cuando el tamaño aumenta. Eso indica que
la gestión explícita de aging y la estructura híbrida de colas/eventos evita el
castigo que sí sufren los baselines.

### 5.4 Mutation testing

- clase objetivo: `SchedulerSimulationService`
- line coverage mutada: 94%
- mutation score: 79%

El resultado supera el umbral de 60% exigido para la validación. Además, el
valor importa por dos razones: la cobertura real de líneas mutadas es alta, y la
fuerza de las pruebas sobre mutantes ejecutados se mantiene en 84%.

---

## Sección 6. Trade-offs

### 6.1 Lo que se ganó

- fairness mensurable
- separación nítida entre dominio e infraestructura
- benchmark comparativo real
- mutation score defendible

### 6.2 Lo que se sacrificó

- simplicidad de implementación
- legibilidad inmediata frente a un baseline trivial
- tiempo adicional de configuración para JMH y PIT

### 6.3 Limitaciones

- la corrida JMH se recortó a `100 000` como máximo para que el experimento sea
  ejecutable de forma local dentro del tiempo disponible
- la infraestructura es batch y deliberadamente minimalista
- los baselines no se sometieron a mutation testing porque no son el artefacto
  principal a defender

---

## Sección 7. Conclusiones

Este proyecto demuestra una idea importante: en algoritmos de scheduling, el
problema real nunca es solo “qué estructura saca más rápido el siguiente
elemento”. El problema es cómo equilibrar **prioridad**, **fairness** y
**verificabilidad**. El MLFQ dirigido por eventos resolvió esa tensión mejor que
las alternativas simples y además dejó un rastro empírico defendible mediante
benchmark y mutation testing.

La lección técnica más valiosa fue aceptar trade-offs de forma explícita. En vez
de forzar una implementación minimalista, se eligió una arquitectura donde cada
pieza tiene una responsabilidad clara: dominio, infraestructura, benchmark y
evidencia. Ese orden hace que la solución sea más defendible académicamente y más
fácil de explicar en una defensa oral.
