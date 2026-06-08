package co.edu.unbosque.service;

import co.edu.unbosque.model.Product;
import co.edu.unbosque.port.ProductCache;
import co.edu.unbosque.port.ProductDatabase;
import co.edu.unbosque.port.StaticCatalog;
import java.util.List;
import java.util.Objects;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProductCatalogService {
    private final ProductDatabase primaryDb;
    private final ProductCache cache;
    private final StaticCatalog fallback;
    private final Logger logger = LoggerFactory.getLogger(ProductCatalogService.class);

    public ProductCatalogService(ProductDatabase primaryDb, ProductCache cache, StaticCatalog fallback) {
        this.primaryDb = Objects.requireNonNull(primaryDb, "primaryDb is required");
        this.cache = Objects.requireNonNull(cache, "cache is required");
        this.fallback = Objects.requireNonNull(fallback, "fallback is required");
    }

    public List<Product> listProducts(String category) {
        try {
            return primaryDb.findByCategory(category);
        } catch (DatabaseException exception) {
            logger.warn("DB primaria no disponible, usando caché. Motivo: {}", exception.getMessage());
        }

        try {
            List<Product> cached = cache.get(category);
            if (cached != null && !cached.isEmpty()) {
                return cached;
            }
            logger.warn("Caché vacío para categoría: {}", category);
        } catch (CacheException exception) {
            logger.warn("Caché no disponible. Motivo: {}", exception.getMessage());
        }

        logger.warn("Usando catálogo estático de emergencia para categoría: {}", category);
        return fallback.getProducts(category);
    }
}
