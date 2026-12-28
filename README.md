# Ingeniería de software en Java

Una colección de laboratorios sobre calidad de software. Compara las propiedades que debe cumplir una estructura con las pruebas que detectan cambios deliberados en el código.

[Pruebas de propiedades](u10-property-testing) · [Pruebas de mutación](u10-mutation-testing)

## Proyectos

| Carpeta | Unidad | Descripción | Tema |
|---------|--------|-------------|------|
| [u1-tdd-inventory](u1-tdd-inventory/) | Post2 U1 | TDD Inventory System (23/23 tests, trazabilidad matrix) | TDD |
| [u9-parallel-pipeline](u9-parallel-pipeline/) | Post1 U9 | Parallel processing pipeline (Streams, CompletableFuture, ForkJoinPool) + JMH | Paralelismo |
| [u10-property-testing](u10-property-testing/) | Post1 U10 | Property-Based Testing con jqwik (SortedList, ConsistentHashRing) | Testing propiedades |
| [u11-refactoring-metrics](u11-refactoring-metrics/) | Post1 U11 | Refactoring metrics-driven (God Class → Strategy + Pipeline) + PMD + JaCoCo | Métricas, patrones |
| [u12-scheduler-core](u12-scheduler-core/) | Post1 U12 | MLFQ Scheduler core (4 niveles de prioridad, aging) | Schedulers |
| [u9-observability-resilience](u9-observability-resilience/) | Post2 U9 | Observability (Micrometer, SLF4J/MDC) + Resilience (CircuitBreaker, RateLimiter) | Observabilidad |
| [u10-mutation-testing](u10-mutation-testing/) | Post2 U10 | Mutation Testing con PIT (85% mutation score) | Testing mutacional |
| [u11-error-handling](u11-error-handling/) | Post2 U11 | Error handling Result<T,E> + graceful degradation | Manejo de errores |
| [u12-scheduler-completo](u12-scheduler-completo/) | Post2 U12 | MLFQ Scheduler completo + JMH + PIT + ADRs | Schedulers completos |

## Tecnologías

- Java 17+
- JMH (benchmarks)
- PIT (mutation testing)
- PMD (static analysis)
- JaCoCo (code coverage)
- jqwik (property-based testing)
- Micrometer (metrics)
- SLF4J / MDC (logging)
- Maven
