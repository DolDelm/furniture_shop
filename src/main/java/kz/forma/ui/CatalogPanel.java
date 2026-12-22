package kz.forma.ui;

import kz.forma.model.Cart;
import kz.forma.model.Product;
import kz.forma.service.CatalogService;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

class CatalogPanel extends JPanel {
    private final CatalogService service;
    private final Cart cart;
    private final Runnable cartChanged;
    private final JTextField search = new JTextField(16);
    private final JComboBox<String> category = new JComboBox<>();
    private final JButton manage = new JButton("Управление");
    private final JButton reset = new JButton("Сбросить");
    private final JButton add = Ui.primary("В корзину");
    private final JLabel status = new JLabel();
    private final JTable table = Ui.table("Название", "Категория", "Цена");
    private final JPanel details = Ui.card(302);
    private List<Product> catalog = List.of();
    private List<Product> visible = List.of();
    private boolean loading;

    CatalogPanel(CatalogService service, Cart cart, Runnable cartChanged) {
        super(new BorderLayout());
        this.service = service;
        this.cart = cart;
        this.cartChanged = cartChanged;

        JPanel page = Ui.page();
        search.putClientProperty("JTextField.placeholderText", "Поиск по названию");
        search.putClientProperty("JTextField.showClearButton", true);
        category.setPreferredSize(new Dimension(210, 40));
        status.setForeground(Ui.MUTED);
        page.add(Ui.row(Ui.label("Каталог мебели", 25, Ui.INK), Box.createHorizontalGlue(),
                search, category, manage), BorderLayout.NORTH);
        page.add(Ui.scroll(table), BorderLayout.CENTER);
        page.add(details, BorderLayout.EAST);
        page.add(status, BorderLayout.SOUTH);
        add(page);

        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(0); }
            public void removeUpdate(DocumentEvent e) { filter(0); }
            public void changedUpdate(DocumentEvent e) { filter(0); }
        });
        category.addActionListener(e -> filter(0));
        table.getSelectionModel().addListSelectionListener(e -> showDetails());
        manage.addActionListener(e -> showMenu());
        add.addActionListener(e -> addSelected());
        reset.addActionListener(e -> {
            search.setText("");
            category.setSelectedIndex(0);
        });
    }

    void reload(long selectedId) {
        if (loading) return;
        setLoading(true);
        Background.run(this, service::load, products -> {
            catalog = products;
            cart.refresh(products);
            cartChanged.run();
            search.setText("");
            category.removeAllItems();
            category.addItem("Все категории");
            products.stream().map(Product::category).distinct().sorted().forEach(category::addItem);
            setLoading(false);
            filter(selectedId);
        }, () -> {
            if (loading) {
                setLoading(false);
                status.setText("Не удалось загрузить каталог. Выберите «Управление» → «Обновить».");
            }
        });
    }

    private void setLoading(boolean value) {
        loading = value;
        manage.setEnabled(!value);
        search.setEnabled(!value);
        category.setEnabled(!value);
        add.setEnabled(!value);
        if (value) status.setText("Обновляем каталог…");
    }

    private void filter(long selectedId) {
        if (loading) return;
        String selected = category.getSelectedIndex() > 0 ? (String) category.getSelectedItem() : null;
        visible = CatalogService.filter(catalog, search.getText(), selected);
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        model.setRowCount(0);
        int row = 0;
        for (Product p : visible) {
            if (p.id() == selectedId) row = model.getRowCount();
            model.addRow(new Object[]{p.name(), p.category(), Ui.money(p.price())});
        }
        if (!visible.isEmpty()) {
            table.setRowSelectionInterval(row, row);
            table.scrollRectToVisible(table.getCellRect(row, 0, true));
        }
        showDetails();
        status.setText("Показано товаров: " + visible.size() + " из " + catalog.size());
    }

    private Product selected() {
        int row = table.getSelectedRow();
        return row < 0 || row >= visible.size() ? null : visible.get(row);
    }

    private void showDetails() {
        details.removeAll();
        Product product = selected();
        JPanel info = Ui.column();
        if (product != null) {
            Ui.addLine(info, Ui.label(product.category().toUpperCase(), 12, Ui.GREEN), 8);
            Ui.addLine(info, Ui.label(product.name(), 23, Ui.INK), 12);
            Ui.addLine(info, Ui.label("Материал", 13, Ui.MUTED), 4);
            Ui.addLine(info, new JLabel(product.material().isBlank() ? "—" : product.material()), 12);
            Ui.addLine(info, Ui.label("Ш × Г × В, см", 13, Ui.MUTED), 4);
            Ui.addLine(info, new JLabel(product.dimensions().isBlank() ? "—" : product.dimensions()), 12);
            Ui.addLine(info, new JSeparator(), 12);
            Ui.addLine(info, Ui.label(Ui.money(product.price()), 25, Ui.GREEN), 12);
            Ui.addLine(info, add, 0);
        } else if (catalog.isEmpty()) {
            Ui.addLine(info, new JLabel("Каталог пуст"), 10);
            Ui.addLine(info, new JLabel("Добавьте товар в «Управлении»."), 0);
        } else if (visible.isEmpty()) {
            Ui.addLine(info, Ui.label("Ничего не найдено", 17, Ui.INK), 18);
            Ui.addLine(info, reset, 0);
        } else {
            Ui.addLine(info, new JLabel("Выберите товар в таблице"), 0);
        }
        details.add(info);
        details.revalidate();
        details.repaint();
    }

    private void addSelected() {
        Product p = selected();
        if (p == null) return;
        try {
            cart.add(p);
            cartChanged.run();
            status.setText("В корзине: " + p.name() + "   ·   Всего товаров: " + cart.count());
        } catch (IllegalArgumentException e) {
            Ui.warning(this, e.getMessage());
        }
    }

    private void showMenu() {
        JPopupMenu menu = new JPopupMenu();
        Product product = selected();
        menu.add("Добавить товар").addActionListener(e -> edit(null));
        if (product != null) {
            menu.add("Изменить товар").addActionListener(e -> edit(product));
            menu.add("Удалить товар").addActionListener(e -> delete(product));
        }
        menu.addSeparator();
        menu.add("Обновить").addActionListener(e -> reload(0));
        menu.show(manage, 0, manage.getHeight());
    }

    private void edit(Product original) {
        Product product = ProductDialog.show(this, original);
        if (product == null) return;
        saveChange(() -> service.save(product));
    }

    private void delete(Product product) {
        int choice = JOptionPane.showOptionDialog(this,
                "Удалить «" + product.name() + "» из каталога и корзины?", "Удаление товара",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                new String[]{"Удалить", "Отмена"}, "Отмена");
        if (choice == 0) {
            saveChange(() -> {
                service.delete(product.id());
                return 0L;
            });
        }
    }

    private void saveChange(java.util.concurrent.Callable<Long> change) {
        setLoading(true);
        Background.run(this, change, id -> SwingUtilities.invokeLater(() -> reload(id)), () -> {
            setLoading(false);
            status.setText("Товаров в каталоге: " + catalog.size());
        });
    }
}
