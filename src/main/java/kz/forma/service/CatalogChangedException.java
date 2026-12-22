package kz.forma.service;

public class CatalogChangedException extends RuntimeException {
    public CatalogChangedException(String productName) {
        super("Товар «" + productName + "» изменён или удалён. Проверьте обновлённую корзину.");
    }
}
