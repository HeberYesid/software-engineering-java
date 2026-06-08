package co.edu.unbosque.port;

import co.edu.unbosque.model.Product;
import co.edu.unbosque.service.DatabaseException;
import java.util.List;

public interface ProductDatabase {
    List<Product> findByCategory(String category) throws DatabaseException;
}
