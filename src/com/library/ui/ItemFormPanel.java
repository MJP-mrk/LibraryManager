package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class ItemFormPanel extends JPanel {
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"Book", "Magazine"});
    private final JTextField titleField = new JTextField(14);
    private final JTextField creatorField = new JTextField(14);
    private final JTextField yearField = new JTextField(14);
    private final JLabel creatorLabel = new JLabel("Author:");
    private final JButton addButton = new JButton("+ Add Item");

    public ItemFormPanel() {
        setLayout(new GridBagLayout());
        TitledBorder titled = BorderFactory.createTitledBorder("New Item");
        setBorder(BorderFactory.createCompoundBorder(titled, new EmptyBorder(8, 8, 8, 8)));

        typeBox.addActionListener(e ->
                creatorLabel.setText("Book".equals(typeBox.getSelectedItem()) ? "Author:" : "Issue #:"));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        addRow(c, 0, new JLabel("Type:"), typeBox);
        addRow(c, 1, new JLabel("Title:"), titleField);
        addRow(c, 2, creatorLabel, creatorField);
        addRow(c, 3, new JLabel("Year:"), yearField);

        c.gridx = 0;
        c.gridy = 4;
        c.gridwidth = 2;
        c.insets = new Insets(14, 4, 4, 4);
        addButton.setBackground(new Color(46, 125, 90));
        addButton.setForeground(Color.WHITE);
        addButton.setFocusPainted(false);
        add(addButton, c);

        c.gridy = 5;
        c.weighty = 1.0;
        c.fill = GridBagConstraints.VERTICAL;
        add(Box.createVerticalGlue(), c);
    }

    private void addRow(GridBagConstraints c, int row, JLabel label, JComponent field) {
        c.gridy = row;
        c.gridwidth = 1;
        c.weightx = 0;
        c.gridx = 0;
        add(label, c);
        c.gridx = 1;
        c.weightx = 1;
        add(field, c);
    }

    public void setOnAdd(Runnable listener) {
        addButton.addActionListener(e -> listener.run());
    }

    public LibraryItem buildItem() {
        String title = titleField.getText();
        String creator = creatorField.getText();
        int year = Integer.parseInt(yearField.getText().trim());

        if ("Book".equals(typeBox.getSelectedItem())) {
            return new Book(title, creator, year);
        }
        int issue = Integer.parseInt(creator.trim());
        return new Magazine(title, issue, year);
    }

    public void clear() {
        titleField.setText("");
        creatorField.setText("");
        yearField.setText("");
        typeBox.setSelectedIndex(0);
        titleField.requestFocusInWindow();
    }
}
