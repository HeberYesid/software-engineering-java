package co.edu.unbosque.scheduler.shared;

import java.util.Objects;
import java.util.function.Function;

public sealed interface Result<T, E> permits Result.Ok, Result.Err {

    static <T, E> Result<T, E> ok(T value) {
        return new Ok<>(value);
    }

    static <T, E> Result<T, E> err(E error) {
        return new Err<>(error);
    }

    boolean isOk();

    default boolean isErr() {
        return !isOk();
    }

    T getOrThrow();

    E errorOrNull();

    <R> Result<R, E> map(Function<T, R> mapper);

    record Ok<T, E>(T value) implements Result<T, E> {

        public Ok {
            Objects.requireNonNull(value, "value");
        }

        @Override
        public boolean isOk() {
            return true;
        }

        @Override
        public T getOrThrow() {
            return value;
        }

        @Override
        public E errorOrNull() {
            return null;
        }

        @Override
        public <R> Result<R, E> map(Function<T, R> mapper) {
            return Result.ok(mapper.apply(value));
        }
    }

    record Err<T, E>(E error) implements Result<T, E> {

        public Err {
            Objects.requireNonNull(error, "error");
        }

        @Override
        public boolean isOk() {
            return false;
        }

        @Override
        public T getOrThrow() {
            if (error instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException(String.valueOf(error));
        }

        @Override
        public E errorOrNull() {
            return error;
        }

        @Override
        public <R> Result<R, E> map(Function<T, R> mapper) {
            return Result.err(error);
        }
    }
}
