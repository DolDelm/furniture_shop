package kz.forma.ui;

import kz.forma.model.Cart;
import kz.forma.service.CatalogService;
import kz.forma.service.OrderService;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private final JTabbedPane tabs = new JTabbedPane();
    private final Cart cart = new Cart();
    private final CatalogPanel catalog;
    private final CartPanel basket;
    private final OrdersPanel history;

    public MainFrame(CatalogService products, OrderService orders) {
        super("Форма  ·  Магазин мебели");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(910, 620));
        setSize(1080, 736);
        setLocationRelativeTo(null);

        catalog = new CatalogPanel(products, cart, this::updateCart);
        basket = new CartPanel(cart, orders, this::updateCart, this::orderPlaced,
                () -> catalog.reload(0), () -> tabs.setSelectedIndex(0));
        history = new OrdersPanel(orders);

        JLabel brand = Ui.label("Форма", 26, Ui.GREEN);
        brand.setBorder(new EmptyBorder(0, 28, 0, 56));
        tabs.putClientProperty("JTabbedPane.leadingComponent", brand);
        tabs.setBackground(Color.WHITE);
        tabs.addTab("Каталог", catalog);
        tabs.addTab("Корзина", basket);
        tabs.addTab("Заказы", history);
        tabs.addChangeListener(e -> {
            if (tabs.getSelectedComponent() == history) history.reload();
        });
        setContentPane(tabs);
        updateCart();
        catalog.reload(0);
    }

    private void updateCart() {
        tabs.setTitleAt(1, cart.count() == 0 ? "Корзина" : "Корзина (" + cart.count() + ")");
        basket.refresh();
    }

    private void orderPlaced(long id) {
        cart.clear();
        updateCart();
        tabs.setSelectedComponent(history);
        JOptionPane.showMessageDialog(this, "Заказ № " + id + " сохранён.", "Форма", JOptionPane.INFORMATION_MESSAGE);
    }
}
