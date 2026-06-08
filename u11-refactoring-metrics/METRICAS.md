# METRICAS.md — Comparación antes / después

## Punto de partida

La clase original `OrderProcessor` concentraba en un solo método responsabilidades
de validación, cálculo, reglas comerciales y persistencia. Eso hacía que una sola
pieza de código tuviera demasiadas razones para cambiar.

## Antes del refactor

- **Clase dominante**: `original/OrderProcessor`
- **Método crítico**: `processOrder(...)`
- **Responsabilidades mezcladas en el mismo método**:
  1. validación de entrada
  2. resolución de descuento
  3. cálculo de subtotal
  4. cálculo de envío
  5. ajuste por pago
  6. persistencia final
- **Problema principal**: alto acoplamiento lógico y baja capacidad de pruebas
  granulares

## Después del refactor

- **Pipeline**: `OrderPipeline`
- **Etapas extraídas**:
  - `ValidationStage`
  - `SubtotalStage`
  - `DiscountStage`
  - `ShippingStage`
  - `PaymentStage`
  - `PersistStage`
- **Strategy**:
  - `DiscountStrategy`
  - `DiscountStrategies`

## Mejora estructural lograda

- la validación ya no compite con las reglas de descuento
- las reglas de descuento quedaron aisladas y sustituibles
- la persistencia dejó de estar acoplada al cálculo monetario
- las pruebas pueden atacar piezas pequeñas en vez de depender del método gigante

## Evidencia automática

- `mvn pmd:check` pasa correctamente
- `mvn test` pasa correctamente
- cobertura global JaCoCo:
  - instrucciones: **91.16%**
  - ramas: **65.67%**
  - líneas: **88.28%**

## Interpretación

La mejora más importante NO es solo el porcentaje de cobertura; es la reducción de
complejidad conceptual. Antes había una pieza única con demasiadas decisiones.
Después hay una secuencia explícita de etapas con responsabilidades separadas,
mucho más cercana a una arquitectura mantenible.
