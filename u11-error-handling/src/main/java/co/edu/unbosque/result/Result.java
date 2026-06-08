package co.edu.unbosque.result;

import java.util.function.Function;

public sealed interface Result<T, E extends Throwable> permits Result.Ok, Result.Err {

    record Ok<T, E extends Throwable>(T value) implements Result<T, E> {
    }

    record Err<T, E extends Throwable>(E error) implements Result<T, E> {
    }

    static <T, E extends Throwable> Result<T, E> ok(T value) {
        return new Ok<>(value);
    }

    static <T, E extends Throwable> Result<T, E> err(E error) {
        return new Err<>(error);
    }

    default boolean isOk() {
        return this instanceof Ok<T, E>;
    }

    default boolean isErr() {
        return this instanceof Err<T, E>;
    }

    default T getOrThrow() {
        return switch (this) {
            case Ok<T, E>(T value) -> value;
            case Err<T, E>(E error) -> throw new RuntimeException(error);
        };
    }

    default <U> Result<U, E> map(Function<T, U> mapper) {
        return switch (this) {
            case Ok<T, E>(T value) -> Result.ok(mapper.apply(value));
            case Err<T, E>(E error) -> Result.err(error);
        };
    }

    default <U> Result<U, E> flatMap(Function<T, Result<U, E>> mapper) {
        return switch (this) {
            case Ok<T, E>(T value) -> mapper.apply(value);
            case Err<T, E>(E error) -> Result.err(error);
        };
    }
}
