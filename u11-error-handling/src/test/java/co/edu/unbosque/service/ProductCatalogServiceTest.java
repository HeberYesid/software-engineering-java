package co.edu.unbosque.service;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import co.edu.unbosque.model.Product;
import co.edu.unbosque.port.ProductCache;
import co.edu.unbosque.port.ProductDatabase;
import co.edu.unbosque.port.StaticCatalog;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class ProductCatalogServiceTest {

    private static final List<Product> STATIC_PRODUCTS = List.of(new Product("s1", "Static", 10.0d));
    private TestDatabase database;
    private TestCache cache;
    private ProductCatalogService service;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        database = new TestDatabase();
        cache = new TestCache();
        StaticCatalog staticCatalog = category -> STATIC_PRODUCTS;
        service = new ProductCatalogService(database, cache, staticCatalog);

        Logger logger = (Logger) LoggerFactory.getLogger(ProductCatalogService.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @Test
    void whenPrimaryDbWorks_returnsPrimaryData() {
        database.products = List.of(new Product("p1", "Laptop", 999.0d));

        List<Product> result = service.listProducts("electronics");

        assertThat(result).hasSize(1);
        assertThat(appender.list).isEmpty();
    }

    @Test
    void whenPrimaryDbFails_fallsBackToCache() {
        database.fail = true;
        cache.products = List.of(new Product("p1", "Laptop", 999.0d));

        List<Product> result = service.listProducts("electronics");

        assertThat(result).hasSize(1);
        assertThat(appender.list).anyMatch(event -> event.getFormattedMessage().contains("usando caché"));
    }

    @Test
    void whenBothDbAndCacheFail_usesStaticFallback() {
        database.fail = true;
        cache.fail = true;

        List<Product> result = service.listProducts("electronics");

        assertThat(result).isEqualTo(STATIC_PRODUCTS);
        assertThat(appender.list).anyMatch(event -> event.getFormattedMessage().contains("catálogo estático"));
    }

    private static final class TestDatabase implements ProductDatabase {
        private boolean fail;
        private List<Product> products = List.of();

        @Override
        public List<Product> findByCategory(String category) throws DatabaseException {
            if (fail) {
                throw new DatabaseException("db down");
            }
            return products;
        }
    }

    private static final class TestCache implements ProductCache {
        private boolean fail;
        private List<Product> products = List.of();

        @Override
        public List<Product> get(String category) throws CacheException {
            if (fail) {
                throw new CacheException("cache down");
            }
            return products;
        }
    }
}
