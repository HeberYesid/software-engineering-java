# U11 Post-Contenido 1 — Refactorización guiada por métricas

## Descripción del proyecto

Este proyecto toma una **God Class** (`OrderProcessor`) y la refactoriza hacia una
solución más mantenible basada en:

- **Strategy** para reglas de descuento
- **Pipeline** para separar las etapas del procesamiento
- objetos de contexto para eliminar acoplamientos innecesarios

La meta no era “mover código por moverlo”, sino reducir responsabilidades por
método y volver más testeable la lógica de:

1. validación
2. subtotal
3. descuento
4. envío
5. ajuste por medio de pago
6. persistencia

## Instrucciones de compilación / ejecución

> Requisito mínimo: **Java 17** y **Maven 3.8+**

### Ejecutar pruebas

```bash
mvn test
```

### Verificar PMD

```bash
mvn pmd:check
```

### Revisar cobertura con JaCoCo

El reporte se genera en:

- `target/site/jacoco/index.html`
- `target/site/jacoco/jacoco.csv`

## Estructura principal

- `src/main/java/.../original/` — versión monolítica inicial
- `src/main/java/.../refactored/` — solución refactorizada
- `METRICAS.md` — comparación antes/después

## Capturas de salida / evidencia

- `docs/evidencia/test-output.txt`
- `docs/evidencia/pmd-output.txt`
- `docs/evidencia/jacoco-summary.txt`

## Resumen verificado

- `mvn test` en verde
- `mvn pmd:check` en verde
- cobertura JaCoCo:
  - instrucciones: **91.16%**
  - ramas: **65.67%**
  - líneas: **88.28%**
