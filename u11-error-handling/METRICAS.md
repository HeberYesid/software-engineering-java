# METRICAS.md — Resumen de calidad

## Alcance medido

- Tipo `Result<T,E>`
- `UserService`
- `ProductCatalogService`

## Escenarios cubiertos

- recuperación exitosa de usuario
- errores por identificador inválido
- usuario inexistente
- registro exitoso
- rechazo por email inválido
- rechazo por email duplicado
- consulta de productos desde DB primaria
- fallback a caché cuando falla la DB
- fallback a catálogo estático cuando falla DB y caché
- cobertura del contrato `map` / `flatMap` de `Result`

## Riesgos reducidos

- errores de negocio tratados como datos en vez de excepciones dispersas
- degradación controlada ante caída de infraestructura primaria
- logging explícito cuando el sistema desciende de nivel

## Evidencia

- ver `docs/evidencia/test-output.txt`
- ver `docs/evidencia/jacoco-summary.txt`

## Cobertura verificada

- instrucciones: **95.09%**
- ramas: **77.78%**
- líneas: **94.74%**
