package kz.forma.model;

public class CourierDelivery extends DeliveryMethod {
    public String name() {
        return "Курьер";
    }

    public long fee() {
        return 3_000;
    }

    public void validate(String address) {
        if (address.isBlank()) {
            throw new IllegalArgumentException("Укажите адрес доставки.");
        }
    }
}
