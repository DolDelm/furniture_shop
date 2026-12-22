package kz.forma.ui;

import kz.forma.model.Cart;
import kz.forma.model.CartItem;
import kz.forma.service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.function.LongConsumer;

class CartPanel extends JPanel {
    private final Cart cart;
    private final Runnable changed;
    private final JTable table = Ui.table("Товар", "Цена", "Количество", "Сумма");
    private final JLabel total = Ui.label("", 24, Ui.GREEN);
    private final JLabel count = new JLabel();
    private final JButton minus = new JButton("−");
    private final JButton plus = new JButton("+");
    private final JButton remove = new JButton("Удалить");
    private final JButton checkout = Ui.primary("Оформить заказ");

    CartPanel(Cart cart, OrderService orders, Runnable changed, LongConsumer onSuccess,
              Runnable onConflict, Runnable openCatalog) {
        super(new BorderLayout());
        this.cart = cart;
        this.changed = changed;
        JButton back = new JButton("В каталог");
        JPanel page = Ui.page();
        page.add(Ui.row(Ui.label("Корзина", 25, Ui.INK), Box.createHorizontalGlue(), back), BorderLayout.NORTH);
        page.add(Ui.scroll(table), BorderLayout.CENTER);
        JPanel summary = Ui.card(265);
        JPanel info = Ui.column();
        Ui.addLine(info, Ui.label("Ваш заказ", 20, Ui.INK), 20);
        Ui.addLine(info, count, 10);
        Ui.addLine(info, total, 22);
        Ui.addLine(info, checkout, 12);
        Ui.addLine(info, Ui.label("Доставка при оформлении", 13, Ui.MUTED), 0);
        summary.add(info);
        page.add(summary, BorderLayout.EAST);
        page.add(Ui.row(new JLabel("Количество"), minus, plus, Box.createHorizontalGlue(), remove),
                BorderLayout.SOUTH);
        add(page);

        table.getSelectionModel().addListSelectionListener(e -> updateControls());
        minus.addActionListener(e -> changeQuantity(-1));
        plus.addActionListener(e -> changeQuantity(1));
        remove.addActionListener(e -> {
            CartItem item = selected();
            if (item == null) return;
            cart.remove(item.product().id());
            changed.run();
        });
        back.addActionListener(e -> openCatalog.run());
        checkout.addActionListener(e -> new CheckoutDialog(this, cart, orders, onSuccess, onConflict).setVisible(true));
    }

    void refresh() {
        int row = Math.max(0, table.getSelectedRow());
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        for (CartItem item : cart.items()) {
            model.addRow(new Object[]{item.product().name(), Ui.money(item.product().price()),
                    item.quantity() + " шт.", Ui.money(item.subtotal())});
        }
        if (model.getRowCount() > 0) {
            row = Math.min(row, model.getRowCount() - 1);
            table.setRowSelectionInterval(row, row);
        }
        count.setText(cart.count() == 0 ? "Корзина пока пуста" : "Товаров: " + cart.count());
        total.setText(Ui.money(cart.subtotal()));
        checkout.setEnabled(cart.count() > 0);
        updateControls();
    }

    private CartItem selected() {
        int row = table.getSelectedRow();
        var items = cart.items();
        return row < 0 || row >= items.size() ? null : items.get(row);
    }

    private void changeQuantity(int delta) {
        CartItem item = selected();
        if (item == null) return;
        cart.changeQuantity(item.product().id(), item.quantity() + delta);
        changed.run();
    }

    private void updateControls() {
        CartItem item = selected();
        minus.setEnabled(item != null && item.quantity() > 1);
        plus.setEnabled(item != null && item.quantity() < 99);
        remove.setEnabled(item != null);
    }
}
