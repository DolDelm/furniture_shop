package kz.forma;

import kz.forma.db.*;
import kz.forma.service.CatalogService;
import kz.forma.service.OrderService;
import kz.forma.ui.MainFrame;
import kz.forma.ui.Ui;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Ui.setup();
        SwingUtilities.invokeLater(() -> {
            try {
                Database db = Database.fromSettings();
                CatalogService catalog = new CatalogService(new JdbcProductRepository(db));
                OrderService orders = new OrderService(new JdbcOrderRepository(db));
                new MainFrame(catalog, orders).setVisible(true);
            } catch (IllegalStateException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Настройка базы", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
