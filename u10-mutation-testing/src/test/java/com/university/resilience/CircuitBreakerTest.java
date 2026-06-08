package com.university.resilience;

import org.junit.jupiter.api.*;
import static org.assertj.core.api.Assertions.*;

class CircuitBreakerTest {

    private CircuitBreaker cb;

    @BeforeEach
    void setUp() {
        cb = new CircuitBreaker(3, 100L);
    }

    @Test
    void circuitStartsClosed() {
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(cb.getFailures()).isEqualTo(0);
    }

    @Test
    void executeSucceeds() {
        String result = cb.execute(() -> "ok");
        assertThat(result).isEqualTo("ok");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void trackFailuresCorrectly() {
        failNTimes(1);
        assertThat(cb.getFailures()).isEqualTo(1);
    }

    private void failNTimes(int n) {
        for (int i = 0; i < n; i++) {
            try {
                cb.execute(() -> { throw new RuntimeException(); });
            } catch (Exception ignored) {}
        }
    }

    @Test
    void opensAfterExactThreshold() {
        // Exactamente 2 fallos → sigue CLOSED
        failNTimes(2);
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        // Exactamente 3 fallos → OPEN
        failNTimes(1);
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);
    }

    @Test
    void openCircuitRejectsExecutions() {
        failNTimes(3); // Open the circuit
        assertThatThrownBy(() -> cb.execute(() -> "ok"))
            .isInstanceOf(CircuitOpenException.class);
    }

    @Test
    void transitionsToHalfOpenAfterTimeout() throws Exception {
        CircuitBreaker fastCb = new CircuitBreaker(1, 50L);
        try { fastCb.execute(() -> { throw new RuntimeException(); }); } catch (Exception ignored) {}
        
        Thread.sleep(60); // Wait for timeout
        assertThatCode(() -> fastCb.execute(() -> "probe")).doesNotThrowAnyException();
        assertThat(fastCb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void halfOpenTransitionsToClosedOnSuccess() throws Exception {
        CircuitBreaker fastCb = new CircuitBreaker(1, 50L);
        try { fastCb.execute(() -> { throw new RuntimeException(); }); } catch (Exception ignored) {}
        
        Thread.sleep(60);
        fastCb.execute(() -> "recovery");
        assertThat(fastCb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        assertThat(fastCb.getFailures()).isEqualTo(0);
    }

    @Test
    void successDoesNotResetFailuresWhenClosed() {
        failNTimes(2);
        cb.execute(() -> "ok"); // onSuccess should NOT reset failures if CLOSED
        failNTimes(1); // 2 + 1 = 3 failures -> Should OPEN
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);
    }
}