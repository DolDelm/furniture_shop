package kz.forma.model;

public record CartItem(Product product, int quantity) {
    public CartItem {
        if (quantity < 1 || quantity > 99) {
            throw new IllegalArgumentException("Количество должно быть от 1 до 99.");
        }
    }

    public long subtotal() {
        return product.price() * quantity;
    }
}
