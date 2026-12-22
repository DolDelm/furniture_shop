package kz.forma.ui;

import kz.forma.model.Product;
import javax.swing.*;
import java.awt.*;

final class ProductDialog {
    private ProductDialog() {}

    static Product show(Component parent, Product original) {
        boolean editing = original != null;
        JTextField name = new JTextField(editing ? original.name() : "", 23);
        JTextField category = new JTextField(editing ? original.category() : "");
        JTextField material = new JTextField(editing ? original.material() : "");
        JTextField size = new JTextField(editing ? original.dimensions() : "");
        JTextField price = new JTextField(editing ? Long.toString(original.price()) : "");
        JPanel form = Ui.column();
        Ui.addLine(form, new JLabel("Название"), 4);
        Ui.addLine(form, name, 10);
        Ui.addLine(form, new JLabel("Категория"), 4);
        Ui.addLine(form, category, 10);
        Ui.addLine(form, new JLabel("Материал"), 4);
        Ui.addLine(form, material, 10);
        Ui.addLine(form, new JLabel("Размеры, см  ·  Ш × Г × В"), 4);
        Ui.addLine(form, size, 10);
        Ui.addLine(form, new JLabel("Цена, ₸"), 4);
        Ui.addLine(form, price, 12);

        String title = editing ? "Изменить товар" : "Новый товар";
        String[] options = {"Сохранить", "Отмена"};
        while (JOptionPane.showOptionDialog(parent, form, title, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE, null, options, options[0]) == 0) {
            try {
                long value = Long.parseLong(price.getText().strip().replace(" ", ""));
                return new Product(editing ? original.id() : 0, name.getText(),
                        category.getText(), material.getText(), size.getText(), value);
            } catch (NumberFormatException e) {
                Ui.warning(parent, "Введите цену целым числом в тенге.");
            } catch (IllegalArgumentException e) {
                Ui.warning(parent, e.getMessage());
            }
        }
        return null;
    }
}
