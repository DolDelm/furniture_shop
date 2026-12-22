package kz.forma.service;

import kz.forma.model.Order;
import kz.forma.model.Purchase;
import java.sql.SQLException;
import java.util.List;

public interface OrderRepository {
    long save(Purchase purchase) throws SQLException;
    List<Order> findAll() throws SQLException;
}
