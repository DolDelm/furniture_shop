package kz.forma.service;

import kz.forma.model.Product;
import java.sql.SQLException;
import java.util.List;

public interface ProductRepository {
    List<Product> findAll() throws SQLException;
    long save(Product product) throws SQLException;
    void delete(long id) throws SQLException;
}
