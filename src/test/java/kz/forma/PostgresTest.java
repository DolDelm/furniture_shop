package kz.forma;

import kz.forma.db.*;
import kz.forma.model.*;
import kz.forma.service.CatalogChangedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "TEST_DB_URL", matches = "jdbc:postgresql://.+/furniture_test")
class PostgresTest {
    private final String schema = "test_" + UUID.randomUUID().toString().replace("-", "");
    private final Database db = new Database(System.getenv("TEST_DB_URL") + "?currentSchema=" + schema,
            System.getenv("TEST_DB_USER"), System.getenv("TEST_DB_PASSWORD"));
    private final JdbcProductRepository products = new JdbcProductRepository(db);
    private final JdbcOrderRepository orders = new JdbcOrderRepository(db);
    private final Cart cart = new Cart();

    @BeforeEach
    void setup() throws Exception {
        try (Connection con = db.open(); Statement sql = con.createStatement()) {
            try (ResultSet rs = sql.executeQuery("SELECT 1")) {
                assertTrue(rs.next());
                assertEquals(1, rs.getInt(1));
            }
            sql.execute("CREATE SCHEMA " + schema);
            sql.execute(Files.readString(Path.of("sql/schema.sql")));
            sql.execute(Files.readString(Path.of("sql/seed.sql")));
        }
        var items = products.findAll();
        assertEquals(10, items.size());
        cart.add(items.get(0));
        cart.add(items.get(1));
        cart.add(items.get(1));
    }

    @AfterEach
    void cleanup() throws SQLException {
        try (Connection con = db.open(); Statement sql = con.createStatement()) {
            sql.execute("DROP SCHEMA IF EXISTS " + schema + " CASCADE");
        }
    }

    @Test
    void productCrud() throws SQLException {
        long id = products.save(new Product(0, "Шкаф", "Шкафы", "Ясень", "", 46000));
        assertEquals(11, products.findAll().size());
        products.save(new Product(id, "Шкаф", "Шкафы", "Дуб", "", 53000));
        assertEquals(53000, products.findAll().get(10).price());
        products.delete(id);
        assertEquals(10, products.findAll().size());
    }

    @Test
    void historySurvivesPriceChangeAndRemoval() throws SQLException {
        long id = orders.save(purchase());
        products.save(new Product(1, "Другой стол", "Столы", "Дуб", "", 50000));
        products.delete(2);
        Order saved = new JdbcOrderRepository(db).findAll().get(0);
        assertEquals(id, saved.id());
        assertEquals(132700, saved.total());
        assertEquals("Стол Норд", saved.lines().get(0).name());
        assertEquals(79900, saved.lines().get(0).price());
        assertEquals(2, saved.lines().get(1).quantity());
    }

    @Test
    void staleCartCannotBeSaved() throws SQLException {
        products.save(new Product(1, "Стол Норд", "Столы", "Дуб", "", 50000));
        assertThrows(CatalogChangedException.class, () -> orders.save(purchase()));
        cart.refresh(products.findAll());
        products.delete(2);
        assertThrows(CatalogChangedException.class, () -> orders.save(purchase()));
        assertTrue(orders.findAll().isEmpty());
    }

    @Test
    void secondItemFailureRollsBackEntirePurchase() throws SQLException {
        try (Connection con = db.open(); Statement sql = con.createStatement()) {
            sql.execute("ALTER TABLE order_items ADD CONSTRAINT fail_second CHECK (quantity = 1)");
            SQLException error = assertThrows(SQLException.class, () -> orders.save(purchase()));
            assertEquals("23514", error.getSQLState());
            try (ResultSet rs = sql.executeQuery("SELECT (SELECT count(*) FROM orders) + (SELECT count(*) FROM order_items)")) {
                assertTrue(rs.next());
                assertEquals(0, rs.getInt(1));
            }
            sql.execute("ALTER TABLE order_items DROP CONSTRAINT fail_second");
        }
        assertEquals(3, cart.count());
        orders.save(purchase());
        assertEquals(1, orders.findAll().size());
    }

    private Purchase purchase() {
        return new Purchase("Тест", "0000000000", new CourierDelivery(), "Дом 1", cart.items());
    }
}
