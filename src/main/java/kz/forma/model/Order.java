package kz.forma.model;

import java.time.LocalDateTime;
import java.util.List;

public record Order(long id, LocalDateTime createdAt, String customer, String phone,
                    String delivery, String address, long fee, long total, List<Line> lines) {
    public Order {
        lines = List.copyOf(lines);
    }

    public record Line(String name, long price, int quantity) {}
}
