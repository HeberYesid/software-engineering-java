# U9 PostContenido 2 - Observabilidad y Patrones de Resiliencia

Este proyecto implementa los tres pilares de observabilidad (métricas, logging estructurado) y patrones de resiliencia críticos para sistemas distribuidos: Circuit Breaker y Token Bucket Rate Limiter.

## Componentes

- **MetricsRegistry (Micrometer):** Expone métricas de operaciones fallidas, exitosas, duraciones y estado actual del circuit breaker (CLOSED=0, OPEN=1, HALF_OPEN=2).
- **ObservableOperation (SLF4J + MDC):** Provee logging estructurado incluyendo el `requestId` para trazabilidad en sistemas multihilo y concurrentes.
- **CircuitBreaker:** Máquina de estados (CLOSED, OPEN, HALF_OPEN) que previene el estrangulamiento de componentes que están experimentando disrupciones o tiempos muertos.
- **TokenBucketRateLimiter:** Previene ataques de estrangulamiento o de negación de servicio al permitir un número fijo de solicitudes por segundo.

## Compilación y Pruebas

**Pre-requisitos:** Java 17+ y Apache Maven.

1. **Compilar el proyecto:**
   ```bash
   mvn clean package
   ```

2. **Ejecutar Pruebas Automatizadas:**
   ```bash
   mvn clean test
   ```
   *Se incluyen pruebas para validación de umbrales del Circuit Breaker, validación limitante del Token Bucket, y tests de la integración concurrente de todos los componentes usando Thread Pools controlados.*