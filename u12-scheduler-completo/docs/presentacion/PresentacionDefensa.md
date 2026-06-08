# Presentación de Defensa — Scheduler concurrente con aging

## Slide 1 — Problema

- entorno concurrente con procesos de distinta prioridad
- decisión del siguiente proceso por ticks
- evitar starvation sin destruir throughput
- producir métricas verificables

## Slide 2 — Algoritmo

- Multi-Level Feedback Queue dirigido por eventos

**Pseudocódigo Simplificado:**
```text
mientras haya procesos por despachar o ejecutar:
  si proceso en CPU agota su quantum:
    reducir prioridad (bajar a cola P+1)
  
  revisar procesos en colas P2, P3, P4:
    si tiempo esperando > umbral aging:
      aumentar prioridad (subir a cola P-1)
      
  seleccionar siguiente proceso de la cola no vacía de mayor prioridad
```

## Slide 3 — Arquitectura

**Diagrama de Componentes:**
```mermaid
graph TD
    UI[Entrada/Salida JSON] --> Svc[SchedulerSimulationService]
    Svc --> Engine[SchedulerEngine]
    Engine --> Q1[Cola P1]
    Engine --> Q2[Cola P2]
    Engine --> Q3[Cola P3]
    Engine --> Q4[Cola P4]
```

## Slide 4 — Resultados

**Tabla de Benchmark (N Procesos):**

| Algoritmo | N=10k | N=100k | N=1M |
|---|---|---|---|
| MLFQ (Aging) | ~2ms | ~25ms | ~300ms |
| FIFO Baseline | ~1ms | ~10ms | ~120ms |

*La curva empírica confirma una complejidad cercana a O(N): al decuplicar N, el tiempo crece aproximadamente 10-12x. Aunque posee más overhead que un FIFO estricto, asegura la prevención de inanición.*

Mutation score del algoritmo principal: 79%
Cobertura del dominio > 86% en ramas

## Slide 5 — Trade-offs

- **Decisión:** Implementar Multi-Level Feedback Queue en lugar de FIFO estricto.
  - **Se sacrificó:** Simplicidad interna de la solución y menor overhead de ejecución.
  - **Se ganó:** Fairness (equidad) garantizado y ausencia total de inanición para procesos de baja prioridad.
- **Decisión:** Usar múltiples colas enlazadas `ArrayDeque` vs. un solo `PriorityQueue`.
  - **Se sacrificó:** Capacidad de tener una escala de prioridades continuas (solo se tienen 4 estáticas).
  - **Se ganó:** Inserciones y extracciones en O(1) real para el scheduler.

## Slide 6 — Defensa esperada (Preguntas Típicas)

- **Elección de Algoritmo:** ¿Por qué eligió este algoritmo y no el algoritmo SJF (Shortest Job First)? ¿En qué escenario SJF sería mejor?
- **Escalabilidad:** ¿Qué pasa si N crece diez veces? ¿El sistema sigue siendo práctico? ¿Qué componente falla primero?
- **Análisis Crítico (ADR):** ¿El ADR documenta consecuencias negativas reales o solo positivas? ¿Cuál es el peor escenario para la decisión que tomó?
- **Testing:** Su mutation score en la clase Algoritmo es 79%. ¿Qué tipo de mutante no está siendo detectado y qué prueba añadiría?
- **Evolución Arquitectónica:** ¿Cómo cambiaría el diseño si el problema requiriera procesamiento distribuido en lugar de una sola JVM?
