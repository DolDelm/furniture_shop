package kz.forma.db;

import kz.forma.model.Product;
import kz.forma.service.ProductRepository;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcProductRepository implements ProductRepository {
    private final Database db;

    public JdbcProductRepository(Database db) {
        this.db = db;
    }

    @Override
    public List<Product> findAll() throws SQLException {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products ORDER BY id";
        try (Connection con = db.open();
             PreparedStatement statement = con.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                products.add(new Product(rs.getLong("id"), rs.getString("name"),
                        rs.getString("category"), rs.getString("material"),
                        rs.getString("dimensions"), rs.getLong("price")));
            }
        }
        return products;
    }

    @Override
    public long save(Product product) throws SQLException {
        boolean isNew = product.id() == 0;
        String sql = isNew
                ? "INSERT INTO products(name, category, material, dimensions, price) VALUES (?,?,?,?,?) RETURNING id"
                : "UPDATE products SET name=?, category=?, material=?, dimensions=?, price=? WHERE id=? RETURNING id";
        try (Connection con = db.open(); PreparedStatement statement = con.prepareStatement(sql)) {
            statement.setString(1, product.name());
            statement.setString(2, product.category());
            statement.setString(3, product.material());
            statement.setString(4, product.dimensions());
            statement.setLong(5, product.price());
            if (!isNew) statement.setLong(6, product.id());
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) throw new IllegalArgumentException("Товар уже удалён. Обновите каталог.");
                return rs.getLong(1);
            }
        }
    }

    @Override
    public void delete(long id) throws SQLException {
        try (Connection con = db.open();
             PreparedStatement statement = con.prepareStatement("DELETE FROM products WHERE id=?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }
}
