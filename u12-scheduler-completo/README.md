# U12 Post-Contenido 2 — Sistema completo del scheduler concurrente

## Descripción del proyecto

Esta entrega evoluciona el núcleo algorítmico de U12Post1 hacia un sistema más
completo con:

- infraestructura de entrada/salida JSON
- benchmarks JMH contra dos baselines
- mutation testing con PIT
- ADR-003 de arquitectura
- informe técnico y presentación para defensa

El algoritmo principal sigue siendo el scheduler multinivel por ticks con aging
dirigido por eventos, pero ahora queda rodeado por piezas de infraestructura y
evidencia experimental.

## Instrucciones de compilación / ejecución

> Requisito mínimo: **Java 17** y **Maven 3.8+**

### Ejecutar pruebas del núcleo + infraestructura

```bash
mvn test
```

### Verificar complejidad con PMD

```bash
mvn pmd:check
```

### Ejecutar benchmark JMH y generar `benchmark-results.json`

```bash
mvn -Dtest=BenchmarkExecutionTest -Dbenchmarks=true "-Djmh.ignoreLock=true" test
```

### Ejecutar mutation testing

```bash
mvn test-compile pitest:mutationCoverage
```

## Estructura principal

- `src/main/java/.../domain/` — modelo y algoritmos del scheduler
- `src/main/java/.../infrastructure/` — lector/escritor JSON y aplicación batch
- `src/test/java/.../benchmark/` — JMH + runner controlado
- `docs/adr/` — ADR-001, ADR-002 y ADR-003
- `docs/report/` — informe técnico
- `docs/presentacion/` — material de defensa

## Archivos clave

- `PROBLEMA.md`
- `BENCHMARK.md`
- `benchmark-results.json`
- `docs/report/InformeTecnico.pdf`
- `docs/presentacion/PresentacionDefensa.pdf`

## Capturas de salida / evidencia

- `docs/evidencia/test-output.txt`
- `docs/evidencia/pmd-output.txt`
- `docs/evidencia/jacoco-summary.txt`
- `docs/evidencia/benchmark-summary.txt`
- `docs/evidencia/pit-summary.txt`

## Resumen verificado

- `mvn test` en verde
- `mvn pmd:check` en verde
- cobertura del dominio:
  - instrucciones: **96.64%**
  - ramas: **86.47%**
  - líneas: **95.16%**
- benchmark JMH generado en `benchmark-results.json`
- PIT sobre el algoritmo principal:
  - mutation score: **79%**
  - line coverage mutada: **94%**
