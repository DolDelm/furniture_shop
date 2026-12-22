package kz.forma.ui;

import kz.forma.model.*;
import kz.forma.service.OrderService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.LongConsumer;

class CheckoutDialog extends JDialog {
    private final Cart cart;
    private final OrderService orders;
    private final JTextField customer = new JTextField(22);
    private final JTextField phone = new JTextField();
    private final JTextField address = new JTextField();
    private final JComboBox<String> method = new JComboBox<>(new String[]{"Самовывоз", "Курьер"});
    private final JLabel fee = new JLabel();
    private final JLabel total = Ui.label("", 22, Ui.GREEN);
    private final JButton submit = Ui.primary("Подтвердить заказ");
    private final JButton cancel = new JButton("Отмена");

    CheckoutDialog(Component parent, Cart cart, OrderService orders, LongConsumer onSuccess,
                   Runnable onConflict) {
        super(SwingUtilities.getWindowAncestor(parent), "Оформление заказа", ModalityType.APPLICATION_MODAL);
        this.cart = cart;
        this.orders = orders;
        JPanel body = new JPanel(new BorderLayout(24, 20));
        body.setBorder(new EmptyBorder(22, 24, 22, 24));
        JPanel panel = Ui.column();
        JPanel summary = Ui.column();
        JTextArea items = new JTextArea(7, 23);
        items.setEditable(false);
        items.setMargin(new Insets(6, 8, 6, 8));
        for (CartItem item : cart.items()) {
            items.append(item.product().name() + "   × " + item.quantity() + "   ·   " + Ui.money(item.subtotal()) + "\n");
        }
        items.setCaretPosition(0);
        Ui.addLine(summary, Ui.label("Состав заказа", 19, Ui.INK), 14);
        Ui.addLine(summary, Ui.scroll(items), 18);
        Ui.addLine(panel, Ui.label("Получатель", 19, Ui.INK), 14);
        Ui.addLine(panel, new JLabel("Имя покупателя"), 4);
        Ui.addLine(panel, customer, 8);
        Ui.addLine(panel, new JLabel("Телефон"), 4);
        Ui.addLine(panel, phone, 8);
        Ui.addLine(panel, new JLabel("Способ получения"), 4);
        Ui.addLine(panel, method, 8);
        Ui.addLine(panel, new JLabel("Адрес доставки"), 4);
        Ui.addLine(panel, address, 14);
        Ui.addLine(summary, new JLabel("Товары   " + Ui.money(cart.subtotal())), 6);
        Ui.addLine(summary, fee, 10);
        Ui.addLine(summary, total, 8);
        body.add(panel, BorderLayout.WEST);
        body.add(summary, BorderLayout.CENTER);
        body.add(Ui.row(cancel, Box.createHorizontalGlue(), submit), BorderLayout.SOUTH);
        setContentPane(body);
        method.addActionListener(e -> showTotal());
        cancel.addActionListener(e -> dispose());
        submit.addActionListener(e -> placeOrder(onSuccess, onConflict));
        setBusy(false);
        showTotal();
        pack();
        setLocationRelativeTo(parent);
    }

    private DeliveryMethod delivery() {
        return method.getSelectedIndex() == 0 ? new Pickup() : new CourierDelivery();
    }

    private void showTotal() {
        address.setEnabled(method.getSelectedIndex() == 1);
        long cost = delivery().fee();
        fee.setText("Доставка   " + Ui.money(cost));
        total.setText("Итого    " + Ui.money(cart.subtotal() + cost));
    }

    private void placeOrder(LongConsumer onSuccess, Runnable onConflict) {
        if (!submit.isEnabled()) return;
        try {
            Purchase purchase = orders.prepare(cart, customer.getText(), phone.getText(),
                    delivery(), address.isEnabled() ? address.getText() : "");
            setBusy(true);
            Background.run(this, () -> orders.place(purchase), id -> {
                dispose();
                onSuccess.accept(id);
            }, () -> setBusy(false), () -> {
                dispose();
                onConflict.run();
            });
        } catch (IllegalArgumentException e) {
            Ui.warning(this, e.getMessage());
        }
    }

    private void setBusy(boolean busy) {
        setDefaultCloseOperation(busy ? DO_NOTHING_ON_CLOSE : DISPOSE_ON_CLOSE);
        submit.setEnabled(!busy);
        submit.setText(busy ? "Сохраняем…" : "Подтвердить заказ");
        cancel.setEnabled(!busy);
        customer.setEnabled(!busy);
        phone.setEnabled(!busy);
        method.setEnabled(!busy);
        address.setEnabled(!busy && method.getSelectedIndex() == 1);
    }
}
