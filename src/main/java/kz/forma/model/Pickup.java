package kz.forma.model;

public class Pickup extends DeliveryMethod {
    public String name() {
        return "Самовывоз";
    }

    public long fee() {
        return 0;
    }

    public void validate(String address) {
        // Для самовывоза адрес покупателя не нужен.
    }
}
