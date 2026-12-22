package kz.forma;

import kz.forma.model.*;
import kz.forma.service.CatalogService;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class StoreTest {
    private final Product chair = new Product(1, "Стул Лён", "Стулья", "Бук", "", 24900);
    private final Product table = new Product(2, "Стол Норд", "Столы", "Дуб", "", 79900);
    private final Cart cart = new Cart();

    @Test
    void quantityIsLimitedAndRepeatedItemsMerge() {
        cart.add(chair);
        cart.add(chair);
        assertEquals(1, cart.items().size());
        assertEquals(2, cart.count());
        assertThrows(IllegalArgumentException.class, () -> cart.changeQuantity(1, 0));
        cart.changeQuantity(1, 99);
        assertThrows(IllegalArgumentException.class, () -> cart.add(chair));
        assertEquals(99, cart.count());
        cart.remove(1);
        assertEquals(0, cart.count());
    }

    @Test
    void checkoutPreservesPricesAndChargesDeliveryOnce() {
        cart.add(chair);
        cart.add(chair);
        cart.add(table);
        assertEquals(129700, cart.subtotal());
        assertEquals(129700, purchase(new Pickup(), "").total());
        Purchase order = purchase(new CourierDelivery(), "Дом 1");
        cart.clear();
        assertEquals(132700, order.total());
        assertEquals(2, order.items().size());
    }

    @Test
    void rejectsInvalidOrders() {
        assertThrows(IllegalArgumentException.class, () -> purchase(new Pickup(), ""));
        cart.add(chair);
        assertThrows(IllegalArgumentException.class, () -> purchase(new CourierDelivery(), " "));
        assertThrows(IllegalArgumentException.class, () ->
                new Purchase("", "1234567", new Pickup(), "", cart.items()));
        assertThrows(IllegalArgumentException.class, () ->
                new Purchase("Тест", "abc", new Pickup(), "", cart.items()));
    }

    @Test
    void validatesProducts() {
        assertThrows(IllegalArgumentException.class, () -> new Product(1, " ", "Столы", "", "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "Стул", " ", "", "", 1));
        assertThrows(IllegalArgumentException.class, () -> new Product(1, "Стул", "Стулья", "", "", 0));
    }

    @Test
    void filterMatchesCyrillicAndCategory() {
        List<Product> products = List.of(chair, table);
        assertEquals(List.of(chair), CatalogService.filter(products, " лЁН ", null));
        assertEquals(List.of(table), CatalogService.filter(products, "", "Столы"));
        assertTrue(CatalogService.filter(products, "Лён", "Столы").isEmpty());
    }

    @Test
    void refreshRemovesMissingItemsAndUsesNewPrices() {
        cart.add(table);
        cart.add(chair);
        cart.add(chair);
        cart.refresh(List.of(new Product(1, "Стул", "Стулья", "", "", 20000)));
        assertEquals(2, cart.count());
        assertEquals(40000, cart.subtotal());
    }

    private Purchase purchase(DeliveryMethod delivery, String address) {
        return new Purchase("Тест", "+7 (000) 000-00-00", delivery, address, cart.items());
    }
}
