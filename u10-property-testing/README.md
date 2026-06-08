# U10 Post-Contenido 1: Property-Based Testing con jqwik

Este proyecto implementa una suite de Property-Based Testing usando la biblioteca `jqwik` para dos estructuras:
- `SortedList`: Una lista que mantiene sus elementos siempre ordenados.
- `ConsistentHashRing`: Una implementación de hashing consistente con nodos virtuales.

## Ejecución de Pruebas
Para ejecutar las pruebas y observar el funcionamiento de las propiedades, usa:
```bash
mvn clean test
```
Las validaciones demuestran las propiedades de orden, determinismo, e idempotencia que un enfoque con propiedades algebraicas (PBT) puede garantizar.

## Análisis de Shrinking

El "shrinking" es una de las capacidades más fuertes de PBT. Al falsificar `SortedList`, se introdujo temporalmente un error de comparación al insertar.

1. **Iteraciones antes del fallo**: `jqwik` lo encontró rápidamente dentro de los 1000 `tries` configurados.
2. **Diferencia entre caso original y shrunk**: El contraejemplo original podía ser una larga lista invertida dependiente del seed aleatorio y de las secuencias generadas. Tras el shrinking, el caso fue minimizado a una lista con exactamente **2 elementos** insertados en el orden que desencadena la falsa validación (ej. `[1, 0]`).
3. **Naturaleza del Bug**: El contraejemplo mínimo revela que la aserción de orden asume un flujo correcto de inserción, pero que un simple par que requiera re-orden y falle el binary search expone la falla. El caso `[1, 0]` indica claramente que la lista falla no por la cantidad de elementos, sino porque invierte el orden del menor/mayor en la adición consecutiva.

PBT es capaz de encontrar este tipo de bugs, que requerirían pruebas exhaustivas manuales o casos Edge en Unit Testing convencional (que probarían secuencias típicas de números en vez de generar entradas caóticas masivas).

## Capturas y Resultados
- La propiedad de Idempotencia garantizó que insertar algo ya ordenado es exitoso.
- El round-trip usando serialización de Jackson verificó que todos los elementos y el orden estructural se mantiene codificado y decodificado.
- El mutation rate para RingHashing superó los falsos mutantes asegurando su correcta asignación de Virtual Nodes en las pruebas.
