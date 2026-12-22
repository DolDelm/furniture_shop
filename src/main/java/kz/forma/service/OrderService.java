package kz.forma.service;

import kz.forma.model.*;
import java.sql.SQLException;
import java.util.List;

public class OrderService {
    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    public Purchase prepare(Cart cart, String name, String phone, DeliveryMethod delivery, String address) {
        return new Purchase(name, phone, delivery, address, cart.items());
    }

    public long place(Purchase purchase) throws SQLException {
        return orders.save(purchase);
    }

    public List<Order> history() throws SQLException {
        return orders.findAll();
    }
}
