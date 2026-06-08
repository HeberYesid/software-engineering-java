package co.edu.unbosque.port;

import co.edu.unbosque.model.Product;
import co.edu.unbosque.service.CacheException;
import java.util.List;

public interface ProductCache {
    List<Product> get(String category) throws CacheException;
}
