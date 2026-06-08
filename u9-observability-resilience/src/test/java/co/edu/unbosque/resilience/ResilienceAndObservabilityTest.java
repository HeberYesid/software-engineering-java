package co.edu.unbosque.resilience;

import co.edu.unbosque.observability.MetricsRegistry;
import co.edu.unbosque.observability.ObservableOperation;
import co.edu.unbosque.service.ExternalPaymentGateway;
import co.edu.unbosque.service.PaymentRequest;
import co.edu.unbosque.service.PaymentResult;
import co.edu.unbosque.service.PaymentService;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ResilienceAndObservabilityTest {

    private SimpleMeterRegistry registry;
    private MetricsRegistry metrics;
    private ObservableOperation observable;

    @BeforeEach
    void setup() {
        registry = new SimpleMeterRegistry();
        metrics = new MetricsRegistry(registry);
        observable = new ObservableOperation(metrics);
    }

    @Test
    void testMetricsErrorRate() {
        observable.execute("op1", () -> "success");
        try {
            observable.execute("op2", () -> { throw new RuntimeException("fail"); });
        } catch (Exception ignored) {}

        assertThat(metrics.getErrorRate()).isEqualTo(0.5); // 1 fallo / 2 totales
    }

    @Test
    void testCircuitBreakerTransitions() throws InterruptedException {
        CircuitBreaker<String> cb = new CircuitBreaker<>(2, 1, 100, metrics);

        cb.execute(() -> "success");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        // Fallo 1
        try { cb.execute(() -> { throw new RuntimeException("fail"); }); } catch (Exception ignored) {}
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);

        // Fallo 2 -> Abre el breaker
        try { cb.execute(() -> { throw new RuntimeException("fail"); }); } catch (Exception ignored) {}
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Fallo rápido
        assertThatThrownBy(() -> cb.execute(() -> "success"))
                .isInstanceOf(CircuitOpenException.class);

        // Esperar timeout
        Thread.sleep(120);

        // Aún parece OPEN hasta que alguien lo evalúe lanzando/intentando
        // El primer éxito lo pasará a CLOSED porque successThreshold es 1
        String res = cb.execute(() -> "success");
        assertThat(res).isEqualTo("success");
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
    }

    @Test
    void testRateLimiterLimits() {
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(5);
        // Consumir todo de una vez
        assertThat(limiter.tryAcquire(5)).isTrue();
        // Exceder (si el lapso es < 1ms probablemente falle, pero aseguremos pidiendo 5 más)
        assertThat(limiter.tryAcquire(5)).isFalse();
    }

    @Test
    void integrationTest() {
        CircuitBreaker<PaymentResult> cb = new CircuitBreaker<>(3, 1, 1000, metrics);
        TokenBucketRateLimiter limiter = new TokenBucketRateLimiter(10);
        ExternalPaymentGateway flakyGateway = mock(ExternalPaymentGateway.class);

        when(flakyGateway.charge(any()))
                .thenThrow(new RuntimeException("timeout 1"))
                .thenThrow(new RuntimeException("timeout 2"))
                .thenThrow(new RuntimeException("timeout 3"))
                .thenReturn(PaymentResult.success("txn-001"));

        PaymentService service = new PaymentService(cb, limiter, observable, flakyGateway);
        PaymentRequest req = new PaymentRequest("req-1", 100.0);

        try { service.processPayment(req); } catch (Exception ignored) {}
        try { service.processPayment(req); } catch (Exception ignored) {}
        try { service.processPayment(req); } catch (Exception ignored) {}

        // 3 fallos -> CB Open
        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);

        // Al intentar de nuevo, debe arrojar CircuitOpenException
        assertThatThrownBy(() -> service.processPayment(req))
                .isInstanceOf(CircuitOpenException.class);
    }

    @Test
    void circuitBreakerIsThreadSafe() throws InterruptedException {
        CircuitBreaker<String> cb = new CircuitBreaker<>(1, 1, 5000, metrics);
        int threads = 20;
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done  = new CountDownLatch(threads);
        AtomicInteger opens  = new AtomicInteger(0);

        for (int i = 0; i < threads; i++) {
            new Thread(() -> {
                try {
                    start.await();
                    cb.execute(() -> { throw new RuntimeException("fail"); });
                } catch (CircuitOpenException e) {
                    opens.incrementAndGet();
                } catch (Exception ignored) {}
                finally { done.countDown(); }
            }).start();
        }
        start.countDown();
        done.await(5, TimeUnit.SECONDS);

        assertThat(cb.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        // Dependiendo del entrelazado y el threshold = 1, la cantidad de "opens" será threads - 1 o similar.
    }
}