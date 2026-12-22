package kz.forma.model;

public abstract class DeliveryMethod {
    public abstract String name();
    public abstract long fee();
    public abstract void validate(String address);
}
