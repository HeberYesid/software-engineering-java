# U12 Post-Contenido 1 — Núcleo algorítmico del scheduler concurrente

## Descripción del proyecto

Este proyecto implementa el **núcleo algorítmico** de un scheduler concurrente por
ticks para un entorno de ejecución de procesos/tareas con prioridades. El sistema
simula un **Multi-Level Feedback Queue** con:

- 4 niveles de prioridad (`P1` máxima, `P4` mínima)
- quantum fijo por turno
- arribos mixtos (procesos al inicio y en ticks posteriores)
- aging por promoción entre colas
- degradación de prioridad cuando un proceso consume su quantum y no termina
- política FIFO dentro de cada cola
- métricas verificables de throughput, espera promedio y starvation

La solución está organizada siguiendo la estructura pedida por el laboratorio:

- `domain/model/` — modelo del problema y métricas
- `domain/service/` — servicio de simulación
- `shared/` — tipo `Result<T,E>`
- `docs/adr/` — decisiones de arquitectura del núcleo

## Instrucciones de compilación / ejecución

> Requisito mínimo: **Java 17** y **Maven 3.8+**

### Ejecutar la suite de pruebas

```bash
mvn test
```

### Verificar complejidad ciclomática con PMD

```bash
mvn pmd:check
```

### Revisar cobertura con JaCoCo

`mvn test` genera el reporte de cobertura en:

- `target/site/jacoco/index.html`
- `target/site/jacoco/jacoco.csv`

## Archivos clave

- `PROBLEMA.md` — especificación formal del problema
- `docs/adr/ADR-001-algoritmo-principal.md` — selección del algoritmo principal
- `docs/adr/ADR-002-estructura-de-datos-central.md` — selección de la EDD central
- `src/main/java/.../SchedulerSimulationService.java` — simulador principal

## Capturas de salida / evidencia

- `docs/evidencia/test-output.txt`
- `docs/evidencia/pmd-output.txt`
- `docs/evidencia/jacoco-summary.txt`

Resumen actual verificado:

- `mvn test` → **15/15** pruebas en verde
- jqwik → **3 propiedades** ejecutadas con 80 intentos cada una
- PMD → `mvn pmd:check` en verde con regla de complejidad del dominio
- Cobertura del dominio:
  - instrucciones: **96.40%**
  - ramas: **83.64%**
  - líneas: **94.53%**

## Resumen técnico

- Estrategia elegida: **MLFQ dirigido por eventos**
- Gestión de arribos/promociones: `PriorityQueue`
- Colas ready: `ArrayDeque` por prioridad
- Pruebas: **12 tests JUnit + 3 propiedades jqwik**
- Objetivo de calidad: mantener la complejidad ciclomática del dominio bajo el
  umbral exigido y cobertura de ramas suficiente para validar el núcleo
