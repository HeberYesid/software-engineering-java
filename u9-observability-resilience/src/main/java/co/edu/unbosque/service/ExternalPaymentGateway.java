package co.edu.unbosque.service;

public interface ExternalPaymentGateway {
    PaymentResult charge(PaymentRequest req);
}