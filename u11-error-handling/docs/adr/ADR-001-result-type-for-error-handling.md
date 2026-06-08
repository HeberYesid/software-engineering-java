# ADR-001 — Result<T,E> para manejo de errores recuperables

## Estado

Aceptado — 2026-05-19

## Contexto

Los casos de negocio del laboratorio producen fallos esperables: usuario
inexistente, email inválido o email duplicado. Modelarlos solo con excepciones
mezcla errores de infraestructura con reglas de negocio y hace más difícil razonar
qué casos son recuperables.

## Opciones consideradas

### Opción A: Excepciones para todo

- Ventajas:
  - implementación rápida
  - familiar para equipos Java
- Desventajas:
  - oculta en la firma qué errores son parte del flujo normal
  - obliga a pruebas con `try/catch` o `assertThrows` para cada caso esperado

### Opción B: `null` / `Optional` + logs

- Ventajas:
  - firma simple para consultas
- Desventajas:
  - no comunica el motivo del fallo
  - `Optional` no modela errores semánticos ricos
  - empuja al consumidor a inferir demasiado

### Opción C: `Result<T,E>` (elegida)

- Ventajas:
  - separa éxito (`Ok`) de fallo (`Err`) explícitamente
  - facilita composición con `map` y `flatMap`
  - vuelve más expresivas las pruebas
- Desventajas:
  - agrega un tipo más al modelo
  - algunos consumidores Java están menos acostumbrados a este estilo

## Decisión

Se adopta `Result<T,E>` para los flujos recuperables del dominio de usuarios.
La motivación NO es “verse funcional”, sino hacer explícito qué errores son parte
del contrato normal del servicio y cuáles no.

## Consecuencias

**Positivas**

- Las firmas comunican mejor la intención del servicio.
- Las pruebas validan `Ok` y `Err` sin depender de excepciones para el flujo normal.

**Negativas**

- El equipo debe mantener disciplina para no mezclar `Result` con excepciones
  arbitrariamente.
- `getOrThrow()` sigue existiendo y puede usarse mal si el consumidor ignora el
  contrato.
