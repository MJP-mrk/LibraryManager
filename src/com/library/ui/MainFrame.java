package com.library.ui;

import com.library.model.Book;
import com.library.model.LibraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private static final Color HEADER_BG = new Color(33, 61, 89);
    private static final Color STRIPE_BG = new Color(240, 245, 250);

    private final Library library = new Library();
    private final ItemFormPanel formPanel = new ItemFormPanel();
    private final JTextField searchField = new JTextField(18);
    private final JLabel statusLabel = new JLabel(" ");

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Type", "Title", "Creator", "Year", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = new JTable(tableModel);

    public MainFrame() {
        super("Library Manager");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));

        styleTable();
        formPanel.setOnAdd(this::addItem);

        add(buildSearchBar(), BorderLayout.NORTH);
        add(formPanel, BorderLayout.WEST);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        seedData();
        refreshTable(library.getAll());

        setSize(1000, 540);
        setMinimumSize(new Dimension(800, 400));
        setLocationRelativeTo(null);
    }

    private JPanel buildSearchBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton searchButton = new JButton("Search");
        JButton clearButton = new JButton("Show All");

        searchButton.addActionListener(e -> refreshTable(library.search(searchField.getText())));
        searchField.addActionListener(e -> searchButton.doClick());   // Enter key searches
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable(library.getAll());
        });

        bar.add(new JLabel("Find:"));
        bar.add(searchField);
        bar.add(searchButton);
        bar.add(clearButton);
        return bar;
    }

    private JPanel buildBottomPanel() {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        JButton deleteButton = new JButton("Delete");
        deleteButton.setForeground(new Color(170, 40, 40));

        borrowButton.addActionListener(e -> borrowItem());
        returnButton.addActionListener(e -> returnItem());
        deleteButton.addActionListener(e -> deleteItem());

        actions.add(borrowButton);
        actions.add(returnButton);
        actions.add(deleteButton);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.WEST);
        bottom.add(actions, BorderLayout.EAST);
        return bottom;
    }

    private void styleTable() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(26);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setAutoCreateRowSorter(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(HEADER_BG);
        header.setForeground(Color.WHITE);
        header.setFont(header.getFont().deriveFont(Font.BOLD));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean selected, boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, focus, row, col);
                if (!selected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : STRIPE_BG);
                    boolean borrowed = String.valueOf(t.getValueAt(row, 5)).startsWith("Borrowed");
                    setForeground(col == 5 && borrowed ? new Color(190, 90, 0) : Color.DARK_GRAY);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setMaxWidth(70);
    }

    private void seedData() {
        library.add(new Book("Atomic Habits", "James Clear", 2018));
        library.add(new Book("Rich Dad Poor Dad", "Robert Kiyosaki", 1997));
    }

    private void refreshTable(List<LibraryItem> items) {
        tableModel.setRowCount(0);
        for (LibraryItem item : items) {
            tableModel.addRow(new Object[]{
                    item.getId(),
                    item.getType(),
                    item.getTitle(),
                    item.getCreator(),
                    item.getYear(),
                    item.isBorrowed() ? "Borrowed by " + item.getBorrower() : "Available"
            });
        }
        statusLabel.setText(items.size() + " item(s) shown, " + library.getAll().size() + " total");
    }

    private void addItem() {
        try {
            LibraryItem item = formPanel.buildItem();
            library.add(item);
            refreshTable(library.getAll());
            formPanel.clear();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Year and magazine issue must be numbers.",
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Invalid input", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void borrowItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;
        if (selected.isBorrowed()) {
            JOptionPane.showMessageDialog(this, "Item is already borrowed.");
            return;
        }
        String borrower = JOptionPane.showInputDialog(this, "Borrower name:");
        if (borrower == null || borrower.trim().isEmpty()) return;
        try {
            selected.borrowItem(borrower);
            refreshTable(library.getAll());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void returnItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;
        if (!selected.isBorrowed()) {
            JOptionPane.showMessageDialog(this, "Item is not borrowed.");
            return;
        }
        selected.returnItem();
        refreshTable(library.getAll());
    }

    private void deleteItem() {
        LibraryItem selected = getSelectedItem();
        if (selected == null) return;
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete \"" + selected.getTitle() + "\"?",
                "Confirm delete", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(selected.getId());
            refreshTable(library.getAll());
        }
    }

    private LibraryItem getSelectedItem() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select an item first.");
            return null;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        int id = (int) tableModel.getValueAt(modelRow, 0);
        return library.findById(id);
    }
}
