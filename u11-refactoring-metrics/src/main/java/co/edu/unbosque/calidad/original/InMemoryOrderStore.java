package co.edu.unbosque.calidad.original;

import java.util.LinkedList;
import java.util.List;

public class InMemoryOrderStore implements OrderStore {
    private final LinkedList<OrderRecord> savedOrders = new LinkedList<>();

    @Override
    public void save(OrderRecord record) {
        savedOrders.add(record);
    }

    public List<OrderRecord> savedOrders() {
        return List.copyOf(savedOrders);
    }
}
