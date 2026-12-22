package kz.forma.model;

import java.util.List;

// Снимок подтверждённой корзины для записи в фоновом потоке.
public record Purchase(String customer, String phone, DeliveryMethod delivery,
                       String address, List<CartItem> items) {
    public Purchase {
        items = List.copyOf(items);
        customer = customer.strip();
        phone = phone.strip();
        address = address.strip();
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Корзина пуста.");
        }
        if (customer.isEmpty()) {
            throw new IllegalArgumentException("Укажите имя покупателя.");
        }
        String digits = phone.replaceAll("[ ()-]", "");
        if (!digits.matches("[+]?[0-9]{7,15}")) {
            throw new IllegalArgumentException("Проверьте телефон. Введите от 7 до 15 цифр.");
        }
        delivery.validate(address);
    }

    public long total() {
        return items.stream().mapToLong(CartItem::subtotal).sum() + delivery.fee();
    }
}
