package co.edu.unbosque.port;

import co.edu.unbosque.model.Product;
import java.util.List;

@FunctionalInterface
public interface StaticCatalog {
    List<Product> getProducts(String category);
}
