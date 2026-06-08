package co.edu.unbosque.calidad.original;

@FunctionalInterface
public interface CustomerRepository {
    boolean isVip(String customerId);
}
