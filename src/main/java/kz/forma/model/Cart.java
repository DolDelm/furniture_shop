package kz.forma.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class Cart {
    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public void add(Product product) {
        CartItem existing = items.get(product.id());
        int quantity = existing == null ? 1 : existing.quantity() + 1;
        items.put(product.id(), new CartItem(product, quantity));
    }

    public void changeQuantity(long productId, int quantity) {
        Product product = items.get(productId).product();
        items.put(productId, new CartItem(product, quantity));
    }

    public void remove(long productId) {
        items.remove(productId);
    }

    public List<CartItem> items() {
        return List.copyOf(items.values());
    }

    public int count() {
        return items.values().stream().mapToInt(CartItem::quantity).sum();
    }

    public long subtotal() {
        return items.values().stream().mapToLong(CartItem::subtotal).sum();
    }

    public void clear() {
        items.clear();
    }

    // После изменения каталога сохраняем количество доступных товаров.
    public void refresh(List<Product> catalog) {
        Map<Long, Product> available = new LinkedHashMap<>();
        for (Product product : catalog) {
            available.put(product.id(), product);
        }
        items.keySet().retainAll(available.keySet());
        items.replaceAll((id, item) -> new CartItem(available.get(id), item.quantity()));
    }
}
