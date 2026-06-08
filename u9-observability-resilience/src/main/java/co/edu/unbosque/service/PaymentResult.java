package co.edu.unbosque.service;

public record PaymentResult(String transactionId, String status) {
    public static PaymentResult success(String id) {
        return new PaymentResult(id, "SUCCESS");
    }
}