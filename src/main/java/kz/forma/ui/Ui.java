package kz.forma.ui;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

public final class Ui {
    static final Color GREEN = new Color(0x215C4D);
    static final Color INK = new Color(0x192F2A);
    static final Color MUTED = new Color(0x5A6D65);
    static final Color CANVAS = new Color(0xF4F7F5);
    static final Color LINE = new Color(0xDFE7E2);

    private Ui() {}

    public static void setup() {
        FlatLightLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 15));
        UIManager.put("Label.foreground", INK);
        UIManager.put("Button.arc", 14);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("Component.focusColor", GREEN);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("TabbedPane.background", Color.WHITE);
        UIManager.put("TabbedPane.selectedBackground", new Color(0xE6F1EB));
        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        UIManager.put("TextField.margin", new Insets(8, 10, 8, 10));
        UIManager.put("ComboBox.padding", new Insets(8, 10, 8, 10));
        UIManager.put("TabbedPane.underlineColor", GREEN);
        UIManager.put("TabbedPane.tabHeight", 52);
        UIManager.put("TabbedPane.tabInsets", new Insets(0, 20, 0, 20));
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", LINE);
        UIManager.put("Table.cellMargins", new Insets(0, 14, 0, 14));
        UIManager.put("TableHeader.height", 36);
        UIManager.put("TableHeader.background", new Color(0xEBF0ED));
        UIManager.put("TableHeader.foreground", MUTED);
    }

    static String money(long amount) {
        return String.format(Locale.US, "%,d ₸", amount).replace(',', ' ');
    }

    static JLabel label(String text, int size, Color color) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(label.getFont().deriveFont(Font.BOLD, (float) size));
        return label;
    }

    static JButton primary(String text) {
        JButton button = new JButton(text);
        button.setBackground(GREEN);
        button.setForeground(Color.WHITE);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        return button;
    }

    static JPanel page() {
        JPanel panel = new JPanel(new BorderLayout(22, 22));
        panel.setBackground(CANVAS);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));
        return panel;
    }

    static JPanel row(Component... components) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        for (Component component : components) {
            if (panel.getComponentCount() > 0) panel.add(Box.createHorizontalStrut(10));
            panel.add(component);
        }
        return panel;
    }

    static JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    static void addLine(JPanel panel, JComponent component, int gap) {
        component.setAlignmentX(Component.LEFT_ALIGNMENT);
        int height = component.getPreferredSize().height;
        if (component instanceof JLabel) {
            height = component.getFontMetrics(component.getFont()).getHeight();
        }
        component.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));
        panel.add(component);
        panel.add(Box.createVerticalStrut(gap));
    }

    static JPanel card(int width) {
        JPanel panel = new JPanel(new BorderLayout(0, 16));
        panel.setPreferredSize(new Dimension(width, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), new EmptyBorder(22, 22, 22, 22)));
        return panel;
    }

    static JTable table(String... headings) {
        DefaultTableModel model = new DefaultTableModel(headings, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.setRowHeight(40);
        table.setForeground(INK);
        table.setFillsViewportHeight(true);
        Color selected = new Color(0xD9ECE3);
        table.setSelectionBackground(selected);
        table.setSelectionForeground(GREEN);
        table.putClientProperty("FlatLaf.style", "selectionInactiveBackground: #D9ECE3; selectionInactiveForeground: #215C4D");
        DefaultTableCellRenderer price = new DefaultTableCellRenderer();
        price.setHorizontalAlignment(SwingConstants.RIGHT);
        table.getColumnModel().getColumn(headings.length - 1).setCellRenderer(price);
        return table;
    }

    static JScrollPane scroll(Component content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(Color.WHITE);
        return pane;
    }

    static void warning(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Форма", JOptionPane.WARNING_MESSAGE);
    }
}
