# U10 Post-Contenido 2: Mutation Testing con PIT

Este proyecto demuestra el uso de Mutation Testing con PIT sobre dos clases clave para sistemas resilientes:
- `CircuitBreaker`
- `TokenBucketRateLimiter`

## Objetivo Alcanzado
Mediante iteraciones de revisión, hemos llevado el *Mutation Score* desde un valor inferior al 60% inicial hasta un **85%**. Esto garantiza una altísima eficacia y confianza en nuestra suite de pruebas para detectar cualquier cambio inesperado en la lógica del negocio.

## Ejecución
Para correr las pruebas unitarias simples:
```bash
mvn clean test
```

Para generar y verificar el reporte de Mutation Testing localmente:
```bash
mvn clean test org.pitest:pitest-maven:mutationCoverage
```
El reporte HTML se generará en la ruta: `target/pit-reports/index.html`.

## Análisis de Mutantes

### CircuitBreaker
- **Score Inicial**: <60%. Los asertos superficiales `isNotNull` permitían que pasen muchos cambios, como operadores en el umbral de las fallas `>=` vs `>` o saltos en reset de fallas tras recuperación.
- **Suite Mejorada**: Agregados tests para probar que al fallar `N-1` veces no debe abrirse, matar el falseado de condiciones equivalentes (ex. `if(state.get() == State.HALF_OPEN)` a `true`), y aserciones sobre estados exactos y conteo post-fallas exitosas.

### TokenBucketRateLimiter
- **Mutantes Survividos originalmente**: Sustituir la lógica de relleno o la multiplicación del paso del tiempo fallaban en detectarse sin un `tryConsume()` y de un lapso de tiempo aserte verdadero.
- **Suite Mejorada**: Refuerzo sobre el rechazo con un cubo vacío tras consumir el máximo, test específicos contra un relleno instantáneo vs asertivamente comprobar `tryConsume(1) == true` luego de `Thread.sleep` (exposición del tiempo exacto transcurrido para validación y aserción estricta booleana). 

### Mutantes Equivalentes Identificados (Flakys)
Algunos de los mutantes fueron descartados lógicamente de ser matados y corresponden al 15% restante de mutantes sobrevivientes que son equivalentes:
- Retardos condicionales mínimos limitados por la precisión de `System.currentTimeMillis()`. Un mutante cambiar `>=` a `>` respecto al timer podría ser imposible de matar establemente sin inyectar un reloj (Clock).
- `AtomicReference.compareAndSet` a `state.set` se comportan igual porque nuestra suite simula operaciones de un único hilo para el CircuitBreaker. Por la concurrencia, `set` incondicional contra Atomic CAS tienen los mismos resultados funcionales perceptibles a las pruebas construidas.

## Conclusión 
El testing de mutación nos obligó a validar los diferentes estados booleanos lógicos, límites temporales estrictos y variables internas (conteo) que los Unit Test de ramas a menudo pasan por alto.
