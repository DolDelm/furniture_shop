package kz.forma.db;

import kz.forma.model.*;
import kz.forma.service.CatalogChangedException;
import kz.forma.service.OrderRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcOrderRepository implements OrderRepository {
    private final Database db;

    public JdbcOrderRepository(Database db) {
        this.db = db;
    }

    @Override
    public long save(Purchase purchase) throws SQLException {
        try (Connection con = db.open()) {
            con.setAutoCommit(false);
            try {
                checkCatalog(con, purchase.items());
                long id = insertOrder(con, purchase);
                insertItems(con, id, purchase.items());
                con.commit();
                return id;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    // До конца транзакции проверенные товары нельзя изменить или удалить.
    private void checkCatalog(Connection con, List<CartItem> items) throws SQLException {
        String sql = "SELECT name, price FROM products WHERE id=? FOR SHARE";
        try (PreparedStatement statement = con.prepareStatement(sql)) {
            for (CartItem item : items) {
                Product product = item.product();
                statement.setLong(1, product.id());
                try (ResultSet rs = statement.executeQuery()) {
                    if (!rs.next() || rs.getLong("price") != product.price()
                            || !rs.getString("name").equals(product.name())) {
                        throw new CatalogChangedException(product.name());
                    }
                }
            }
        }
    }

    private long insertOrder(Connection con, Purchase purchase) throws SQLException {
        String sql = """
                INSERT INTO orders(customer_name, phone, delivery_type, address, delivery_fee, total)
                VALUES (?, ?, ?, ?, ?, ?) RETURNING id
                """;
        try (PreparedStatement statement = con.prepareStatement(sql)) {
            statement.setString(1, purchase.customer());
            statement.setString(2, purchase.phone());
            statement.setString(3, purchase.delivery().name());
            statement.setString(4, purchase.address());
            statement.setLong(5, purchase.delivery().fee());
            statement.setLong(6, purchase.total());
            try (ResultSet rs = statement.executeQuery()) {
                rs.next();
                return rs.getLong(1);
            }
        }
    }

    private void insertItems(Connection con, long id, List<CartItem> items) throws SQLException {
        String sql = """
                INSERT INTO order_items(order_id, product_id, product_name, unit_price, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (PreparedStatement statement = con.prepareStatement(sql)) {
            for (CartItem item : items) {
                statement.setLong(1, id);
                statement.setLong(2, item.product().id());
                statement.setString(3, item.product().name());
                statement.setLong(4, item.product().price());
                statement.setInt(5, item.quantity());
                statement.executeUpdate();
            }
        }
    }

    @Override
    public List<Order> findAll() throws SQLException {
        String sql = """
                SELECT o.*, i.product_name, i.unit_price, i.quantity
                FROM orders o JOIN order_items i ON o.id = i.order_id
                ORDER BY o.id DESC, i.id
                """;
        List<Order> result = new ArrayList<>();
        try (Connection con = db.open();
             PreparedStatement statement = con.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            // У одного заказа несколько строк. Собираем их по порядку.
            boolean hasRow = rs.next();
            while (hasRow) {
                long id = rs.getLong("id");
                var created = rs.getTimestamp("created_at").toLocalDateTime();
                String name = rs.getString("customer_name");
                String phone = rs.getString("phone");
                String delivery = rs.getString("delivery_type");
                String address = rs.getString("address");
                long fee = rs.getLong("delivery_fee");
                long total = rs.getLong("total");
                List<Order.Line> lines = new ArrayList<>();
                do {
                    lines.add(new Order.Line(rs.getString("product_name"),
                            rs.getLong("unit_price"), rs.getInt("quantity")));
                    hasRow = rs.next();
                } while (hasRow && rs.getLong("id") == id);
                result.add(new Order(id, created, name, phone, delivery, address, fee, total, lines));
            }
        }
        return result;
    }
}
