package com.university.resilience;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class CircuitBreaker {
    public enum State { CLOSED, OPEN, HALF_OPEN }

    private final int failureThreshold;
    private final long resetTimeoutMs;
    private final AtomicReference<State> state;
    private final AtomicInteger failures;
    private volatile long openedAt;

    public CircuitBreaker(int failureThreshold, long resetTimeoutMs) {
        this.failureThreshold = failureThreshold;
        this.resetTimeoutMs   = resetTimeoutMs;
        this.state    = new AtomicReference<>(State.CLOSED);
        this.failures = new AtomicInteger(0);
    }

    public <T> T execute(Supplier<T> operation) {
        if (state.get() == State.OPEN) {
            if (System.currentTimeMillis() - openedAt >= resetTimeoutMs) {
                state.compareAndSet(State.OPEN, State.HALF_OPEN);
            } else {
                throw new CircuitOpenException("Circuit is OPEN");
            }
        }
        try {
            T result = operation.get();
            onSuccess();
            return result;
        } catch (Exception e) {
            onFailure();
            throw e;
        }
    }

    private void onSuccess() {
        if (state.get() == State.HALF_OPEN) {
            state.set(State.CLOSED);
            failures.set(0);
        }
    }

    private void onFailure() {
        int count = failures.incrementAndGet();
        if (count >= failureThreshold) {
            state.set(State.OPEN);
            openedAt = System.currentTimeMillis();
        }
    }

    public State getState() { return state.get(); }
    public int getFailures() { return failures.get(); }
}