package kz.forma.model;

public record Product(long id, String name, String category, String material, String dimensions, long price) {
    public Product {
        name = name.strip();
        category = category.strip();
        material = material.strip();
        dimensions = dimensions.strip();
        if (name.isEmpty() || category.isEmpty()) {
            throw new IllegalArgumentException("Укажите название и категорию.");
        }
        if (price < 1 || price > 999_999_999) {
            throw new IllegalArgumentException("Цена должна быть от 1 до 999 999 999 ₸.");
        }
    }
}
