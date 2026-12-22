package kz.forma.ui;

import kz.forma.model.Order;
import kz.forma.service.OrderService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

class OrdersPanel extends JPanel {
    private final OrderService service;
    private final JButton refresh = new JButton("Обновить");
    private final JTable table = Ui.table("Номер", "Оформлен", "Покупатель", "Итого");
    private final JTextArea details = new JTextArea();
    private final JLabel status = new JLabel();
    private List<Order> orders = List.of();

    OrdersPanel(OrderService service) {
        super(new BorderLayout());
        this.service = service;
        JPanel page = Ui.page();
        page.add(Ui.row(Ui.label("Заказы", 25, Ui.INK), Box.createHorizontalGlue(), refresh), BorderLayout.NORTH);
        table.getColumnModel().getColumn(0).setPreferredWidth(42);
        table.getColumnModel().getColumn(1).setPreferredWidth(124);
        page.add(Ui.scroll(table), BorderLayout.CENTER);
        JPanel card = Ui.card(315);
        card.add(Ui.label("Детали заказа", 20, Ui.INK), BorderLayout.NORTH);
        details.setEditable(false);
        details.setLineWrap(true);
        details.setWrapStyleWord(true);
        details.setForeground(Ui.INK);
        details.setBackground(Color.WHITE);
        JScrollPane scroll = Ui.scroll(details);
        scroll.setBorder(null);
        card.add(scroll);
        page.add(card, BorderLayout.EAST);
        status.setForeground(Ui.MUTED);
        page.add(status, BorderLayout.SOUTH);
        add(page);
        refresh.addActionListener(e -> reload());
        table.getSelectionModel().addListSelectionListener(e -> displayOrder());
    }

    void reload() {
        if (!refresh.isEnabled()) return;
        refresh.setEnabled(false);
        status.setText("Загружаем заказы…");
        Background.run(this, service::history, result -> {
            orders = result;
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            model.setRowCount(0);
            DateTimeFormatter format = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
            for (Order order : orders) {
                model.addRow(new Object[]{"№ " + order.id(), format.format(order.createdAt()),
                        order.customer(), Ui.money(order.total())});
            }
            if (!orders.isEmpty()) table.setRowSelectionInterval(0, 0);
            displayOrder();
            status.setText("Всего заказов: " + orders.size());
        }, () -> {
            refresh.setEnabled(true);
            if (status.getText().equals("Загружаем заказы…")) status.setText("Обновите список заказов.");
        });
    }

    private void displayOrder() {
        int index = table.getSelectedRow();
        if (index < 0 || index >= orders.size()) {
            details.setText(orders.isEmpty() ? "Пока нет заказов." : "Выберите заказ в таблице.");
            return;
        }
        Order order = orders.get(index);
        details.setText(order.customer() + "\n" + order.phone() + "\n\n" + order.delivery() + "\n");
        if (!order.address().isBlank()) details.append(order.address() + "\n");
        details.append("\n");
        for (Order.Line line : order.lines()) {
            details.append(line.name() + "\n" + line.quantity() + " × " + Ui.money(line.price())
                    + "   =   " + Ui.money(line.price() * line.quantity()) + "\n\n");
        }
        details.append("Доставка   " + Ui.money(order.fee()) + "\nИтого   " + Ui.money(order.total()));
        details.setCaretPosition(0);
    }
}
