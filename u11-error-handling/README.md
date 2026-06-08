# U11 Post-Contenido 2 — Manejo robusto de errores

## Descripción del proyecto

Este proyecto implementa dos capacidades centrales:

1. un tipo `Result<T,E>` para modelar errores de negocio sin depender de un
   flujo caótico de excepciones;
2. una estrategia de **graceful degradation** para el catálogo de productos,
   con fallback desde base de datos primaria hacia caché y, finalmente, un
   catálogo estático de emergencia.

El repositorio también documenta dos decisiones de arquitectura con ADR:

- `ADR-001`: uso de `Result<T,E>` para errores recuperables
- `ADR-002`: cadena de degradación controlada para lectura de productos

## Instrucciones de compilación / ejecución

> Requisito mínimo: **Java 17** y **Maven 3.8+**

### Ejecutar la suite de pruebas

```bash
mvn test
```

### Revisar cobertura con JaCoCo

El reporte se genera después de `mvn test` en:

- `target/site/jacoco/index.html`
- `target/site/jacoco/jacoco.csv`

## Estructura principal

- `src/main/java/co/edu/unbosque/result/` — tipo `Result`
- `src/main/java/co/edu/unbosque/service/` — servicios de usuario y catálogo
- `src/main/java/co/edu/unbosque/port/` — puertos para repositorio, validador, DB, caché y fallback
- `docs/adr/` — decisiones arquitectónicas

## Capturas de salida / evidencia

- `docs/evidencia/test-output.txt`
- `docs/evidencia/jacoco-summary.txt`

## Resumen verificado

- `mvn test` en verde con **13/13** pruebas
- cobertura JaCoCo generada automáticamente:
  - instrucciones: **95.09%**
  - ramas: **77.78%**
  - líneas: **94.74%**
- escenarios de fallback cubiertos con pruebas
- contratos del tipo `Result` cubiertos con pruebas unitarias
