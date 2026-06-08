# ADR-003 — Persistencia JSON y aplicación batch mínima

## Estado

Aceptado — 2026-05-19

## Contexto

La segunda entrega exige una capa de infraestructura capaz de leer una carga de
entrada y persistir los resultados del scheduler sin acoplarse directamente a la
implementación concreta del algoritmo.

## Opciones consideradas

### Opción A: Mantener todo en memoria y exponer solo tests

- Ventajas:
  - cero complejidad adicional
- Desventajas:
  - no satisface la entrega de sistema completo
  - no deja rastro reutilizable de simulaciones

### Opción B: Serialización binaria ad-hoc

- Ventajas:
  - potencialmente compacta
- Desventajas:
  - menos legible para evaluación académica
  - mala inspección manual del resultado

### Opción C: JSON + aplicación batch mínima (elegida)

- Ventajas:
  - interoperable
  - fácil de inspeccionar
  - separa lector/escritor del motor vía `SchedulerEngine`
- Desventajas:
  - más verboso que binario
  - depende de una librería externa (`Jackson`)

## Decisión

Se adopta infraestructura JSON con:

- `JsonSimulationRequestReader`
- `JsonSchedulerReportWriter`
- `SchedulerBatchApplication`

La aplicación batch orquesta la lectura, la ejecución y la persistencia a través
del puerto `SchedulerEngine`.

## Consecuencias

**Positivas**

- `infrastructure/` depende del dominio por interfaz y modelo, no por detalles
  internos del algoritmo
- la salida del experimento se puede archivar y comparar

**Negativas**

- se acepta mayor verbosidad del formato
- la serialización es suficiente para laboratorio, pero no para producción de alto volumen
