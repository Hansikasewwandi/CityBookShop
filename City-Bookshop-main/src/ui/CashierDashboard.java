package ui;

import model.*;
import service.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import ui.theme.*;

public class CashierDashboard extends JFrame {
    // NOTE: Colors are driven by PremiumTheme (dark mode).

    private Cashier cashier;
    private BookService bookService;
    private DefaultTableModel tableModel;
    private JTable bookTable;
    private TableRowSorter<DefaultTableModel> bookTableSorter;
    
    public CashierDashboard(Cashier cashier) {
        this.cashier = cashier;
        this.bookService = new BookService();
        setupUI();
        loadBooks();
    }
    
    private void setupUI() {
        PremiumTheme.apply();

        setTitle("Cashier Dashboard - City Bookshop");
        setSize(1000, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Global Header Panel - Same as ManagerDashboard
        JPanel headerPanel = createGlobalHeader();

        // Search Panel with Real-time Search
        JPanel searchPanel = new RoundedPanel(16);
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(PremiumTheme.SURFACE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
            new ShadowBorder(16, new Color(0,0,0,120), 10, 6, 10, 10, 10),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        JLabel searchLabel = new JLabel("🔍 Search by:");
        searchLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchLabel.setForeground(PremiumTheme.TEXT);
        JComboBox<String> searchType = new JComboBox<>(new String[]{"Title", "Category", "Price Range"});
        searchType.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        searchType.setBackground(PremiumTheme.SURFACE_2);
        searchType.setForeground(PremiumTheme.TEXT);

        JTextField searchField = PremiumTheme.textField(20);
        JTextField minPriceField = PremiumTheme.textField(8);
        JTextField maxPriceField = PremiumTheme.textField(8);
        JLabel minLabel = new JLabel("Min:");
        minLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        minLabel.setForeground(PremiumTheme.MUTED);
        JLabel maxLabel = new JLabel("Max:");
        maxLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        maxLabel.setForeground(PremiumTheme.MUTED);
        JButton clearButton = PremiumTheme.dangerButton("Clear");

        minPriceField.setVisible(false);
        maxPriceField.setVisible(false);
        minLabel.setVisible(false);
        maxLabel.setVisible(false);

        // Real-time search with DocumentListener using RowFilter
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filterTable(searchField.getText()); }
            public void removeUpdate(DocumentEvent e) { filterTable(searchField.getText()); }
            public void insertUpdate(DocumentEvent e) { filterTable(searchField.getText()); }
        });

        // Real-time price range filtering with DocumentListener
        DocumentListener priceRangeListener = new DocumentListener() {
            public void changedUpdate(DocumentEvent e) { filterTableByPriceRange(minPriceField, maxPriceField); }
            public void removeUpdate(DocumentEvent e) { filterTableByPriceRange(minPriceField, maxPriceField); }
            public void insertUpdate(DocumentEvent e) { filterTableByPriceRange(minPriceField, maxPriceField); }
        };
        minPriceField.getDocument().addDocumentListener(priceRangeListener);
        maxPriceField.getDocument().addDocumentListener(priceRangeListener);

        searchType.addActionListener(e -> {
            String selected = (String) searchType.getSelectedItem();
            if ("Price Range".equals(selected)) {
                searchField.setVisible(false);
                minPriceField.setVisible(true);
                maxPriceField.setVisible(true);
                minLabel.setVisible(true);
                maxLabel.setVisible(true);
                // Clear text filter and apply price range filter
                searchField.setText("");
                filterTableByPriceRange(minPriceField, maxPriceField);
            } else {
                searchField.setVisible(true);
                minPriceField.setVisible(false);
                maxPriceField.setVisible(false);
                minLabel.setVisible(false);
                maxLabel.setVisible(false);
                // Clear price fields and apply text filter
                minPriceField.setText("");
                maxPriceField.setText("");
                filterTable(searchField.getText());
            }
        });

        clearButton.addActionListener(e -> {
            searchField.setText("");
            minPriceField.setText("");
            maxPriceField.setText("");
            bookTableSorter.setRowFilter(null);
        });

        searchPanel.add(searchLabel);
        searchPanel.add(searchType);
        searchPanel.add(searchField);
        searchPanel.add(minLabel);
        searchPanel.add(minPriceField);
        searchPanel.add(maxLabel);
        searchPanel.add(maxPriceField);
        searchPanel.add(clearButton);

        // Book Table with Modern Styling
        String[] columnNames = {"ID", "Title", "Author", "Category", "Price", "Stock", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        bookTable = new JTable(tableModel);
        PremiumTheme.styleTable(bookTable);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Add TableRowSorter for filtering
        bookTableSorter = new TableRowSorter<>(tableModel);
        bookTable.setRowSorter(bookTableSorter);

        JScrollPane scrollPane = new JScrollPane(bookTable);

        // Button Panel (No User/Category management - Cashier restricted access)
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(PremiumTheme.BG);

        JButton viewButton = PremiumTheme.ghostButton("👁️ View Details");
        JButton refreshButton = PremiumTheme.ghostButton("🔄 Refresh");

        viewButton.addActionListener(e -> showBookDetails());
        refreshButton.addActionListener(e -> loadBooks());

        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        // Main Layout
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    /**
     * Creates the global header with professional layout - Same as ManagerDashboard
     */
    private JPanel createGlobalHeader() {
        GradientPanel headerPanel = new GradientPanel(new Color(15, 23, 42), new Color(30, 64, 175));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(1100, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        JLabel titleLabel = new JLabel("City Bookshop  •  Cashier Console");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + cashier.getUsername() + " (CASHIER)");
        welcomeLabel.setForeground(new Color(226, 232, 240));
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton logoutButton = PremiumTheme.dangerButton("Logout");
        logoutButton.setPreferredSize(new Dimension(110, 36));
        logoutButton.addActionListener(e -> logout());

        rightPanel.add(welcomeLabel);
        rightPanel.add(logoutButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    // Legacy flat button builder removed. Use PremiumTheme buttons instead.
    
    private void loadBooks() {
        tableModel.setRowCount(0);
        for (Book book : bookService.getAllBooks()) {
            tableModel.addRow(new Object[]{
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                String.format("$%.2f", book.getPrice()),
                book.getStockQuantity(),
                book.isInStock() ? "In Stock" : "Out of Stock"
            });
        }
    }
    
    /**
     * Filters the book table using RowFilter across Title, Category, and Price columns
     */
    private void filterTable(String searchText) {
        if (searchText.trim().isEmpty()) {
            bookTableSorter.setRowFilter(null);
        } else {
            // Create a RowFilter that searches across Title (column 1), Category (column 3), and Price (column 4)
            RowFilter<DefaultTableModel, Object> rowFilter = new RowFilter<DefaultTableModel, Object>() {
                @Override
                public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                    String searchLower = searchText.toLowerCase();

                    // Check Title (column 1)
                    String title = entry.getStringValue(1).toLowerCase();
                    if (title.contains(searchLower)) {
                        return true;
                    }

                    // Check Category (column 3)
                    String category = entry.getStringValue(3).toLowerCase();
                    if (category.contains(searchLower)) {
                        return true;
                    }

                    // Check Price (column 4)
                    String price = entry.getStringValue(4).toLowerCase();
                    if (price.contains(searchLower)) {
                        return true;
                    }

                    return false;
                }
            };

            bookTableSorter.setRowFilter(rowFilter);
        }
    }

    /**
     * Filters the book table by price range using RowFilter on the Price column
     */
    private void filterTableByPriceRange(JTextField minPriceField, JTextField maxPriceField) {
        String minText = minPriceField.getText().trim();
        String maxText = maxPriceField.getText().trim();

        if (minText.isEmpty() && maxText.isEmpty()) {
            bookTableSorter.setRowFilter(null);
            return;
        }

        RowFilter<DefaultTableModel, Object> rowFilter = new RowFilter<DefaultTableModel, Object>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                // Price is in column 4 with format "$xx.xx"
                String priceStr = entry.getStringValue(4).replace("$", "").trim();
                try {
                    double price = Double.parseDouble(priceStr);
                    double min = minText.isEmpty() ? 0 : Double.parseDouble(minText);
                    double max = maxText.isEmpty() ? Double.MAX_VALUE : Double.parseDouble(maxText);
                    return price >= min && price <= max;
                } catch (NumberFormatException ex) {
                    return true;
                }
            }
        };

        bookTableSorter.setRowFilter(rowFilter);
    }

    private void showBookDetails() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to view details", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) tableModel.getValueAt(selectedRow, 0);
        Book book = bookService.findBookById(bookId);
        
        if (book != null) {
            String details = String.format(
                "Book Details:\n\n" +
                "ID: %s\n" +
                "Title: %s\n" +
                "Author: %s\n" +
                "Category: %s\n" +
                "Price: $%.2f\n" +
                "Stock: %d\n" +
                "Status: %s",
                book.getBookId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getPrice(),
                book.getStockQuantity(),
                book.isInStock() ? "In Stock" : "Out of Stock"
            );
            
            JOptionPane.showMessageDialog(this, details, "Book Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to logout?",
            "Confirm Logout",
            JOptionPane.YES_NO_OPTION
        );
        
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginWindow();
        }
    }
}
