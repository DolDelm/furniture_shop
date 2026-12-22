package kz.forma.service;

import kz.forma.model.Product;
import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

public class CatalogService {
    private final ProductRepository products;

    public CatalogService(ProductRepository products) {
        this.products = products;
    }

    public List<Product> load() throws SQLException {
        return products.findAll();
    }

    public static List<Product> filter(List<Product> catalog, String search, String category) {
        String query = search.strip().toLowerCase(Locale.ROOT);
        return catalog.stream()
                .filter(p -> category == null || p.category().equals(category))
                .filter(p -> p.name().toLowerCase(Locale.ROOT).contains(query))
                .toList();
    }

    public long save(Product product) throws SQLException {
        return products.save(product);
    }

    public void delete(long id) throws SQLException {
        products.delete(id);
    }
}
