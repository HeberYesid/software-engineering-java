package co.edu.unbosque.calidad.refactored;

@FunctionalInterface
public interface Stage<T> {
    T process(T context);

    default Stage<T> then(Stage<T> next) {
        return context -> next.process(process(context));
    }
}
