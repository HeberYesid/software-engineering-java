package co.edu.unbosque.service;

import co.edu.unbosque.observability.ObservableOperation;
import co.edu.unbosque.resilience.CircuitBreaker;
import co.edu.unbosque.resilience.RateLimitException;
import co.edu.unbosque.resilience.TokenBucketRateLimiter;

public class PaymentService {
    private final CircuitBreaker<PaymentResult> cb;
    private final TokenBucketRateLimiter rateLimiter;
    private final ObservableOperation observable;
    private final ExternalPaymentGateway gateway; // puede fallar

    public PaymentService(CircuitBreaker<PaymentResult> cb,
                          TokenBucketRateLimiter rateLimiter,
                          ObservableOperation observable,
                          ExternalPaymentGateway gateway) {
        this.cb = cb;
        this.rateLimiter = rateLimiter;
        this.observable = observable;
        this.gateway = gateway;
    }

    public PaymentResult processPayment(PaymentRequest req) {
        // 1. Rate limiting — rechazar si excede el límite
        if (!rateLimiter.tryAcquire()) {
            throw new RateLimitException("Límite de solicitudes alcanzado");
        }
        // 2. Circuit breaker + observabilidad
        return observable.execute("processPayment", () ->
                cb.execute(() -> gateway.charge(req))
        );
    }
}