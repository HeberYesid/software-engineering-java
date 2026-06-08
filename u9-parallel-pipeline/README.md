# U9 PostContenido 1 - Pipeline de Procesamiento Paralelo y JMH

Este proyecto implementa y compara varias estrategias de paralelismo para optimizar un pipeline de procesamiento utilizando Streams Secuenciales, Parallel Streams, CompletableFuture (Async) y ForkJoinPool.

## Compilación y Ejecución

**Pre-requisitos:** Java 17 o superior y Maven.

1. **Compilar el proyecto y ejecutar los tests unitarios de regresión:**
   ```bash
   mvn clean package
   ```

2. **Ejecutar los benchmarks de JMH:**
   ```bash
   java -jar target/benchmarks.jar
   ```

## Interpretación de Resultados Esperada

| Implementación       | Throughput | Latencia Promedio | Observación                                                          |
|----------------------|------------|-------------------|----------------------------------------------------------------------|
| `sequential()`       | Baseline   | Baseline          | Referencia; la etapa enrich domina la latencia simulando I/O.        |
| `parallelStream()`   | Mejora ↑   | Mejora leve       | Limitado por operaciones I/O-bound (enrich) bloqueando commonPool.   |
| `processAsync()`     | Óptimo ↑↑↑ | Muy baja ↓↓↓      | Mejora significativa: I/O-bound optimizado usando un pool dedicado.  |
| `forkJoin()`         | Mejora ↑   | Mejora leve       | Similar a parallelStream, ideal en tareas CPU pero sufre bloqueos I/O.|

## Conclusiones (Ley de Amdahl y Speedup empírico)

El método `processAsync()` suele ser el más rápido en nuestra prueba, lo que demuestra la limitación práctica que indica la Ley de Amdahl cuando hay fracciones secuenciales dominantes o recursos limitados.

- **Speedup Teórico vs Empírico**: Debido a que la etapa de `enrich` es simulada como I/O-bound y bloquea, el pool común del ForkJoin (usado en `parallelStream` y `forkJoin`) se satura muy rápidamente frente al executor dedicado que utiliza `CompletableFuture`.
- **Cuello de Botella Remanente**: Sigue siendo el `enrich()` por latencia de red/I/O, pero al evitar bloquear la CPU con workers limitados podemos procesar más registros en paralelo, pasando la botella al final real de recursos del CPU para el `transform()`.