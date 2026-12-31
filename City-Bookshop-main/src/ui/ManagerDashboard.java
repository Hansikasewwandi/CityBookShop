package ui;

import model.*;
import service.*;
import javax.swing.*;
import javax.swing.table.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import ui.theme.*;

public class ManagerDashboard extends JFrame {
    // NOTE: Colors are now driven by PremiumTheme (dark mode).

    private Manager manager;
    private BookService bookService;
    private CategoryService categoryService;
    private UserService userService;

    private JTabbedPane tabbedPane;
    private DefaultTableModel bookTableModel;
    private JTable bookTable;
    private TableRowSorter<DefaultTableModel> bookTableSorter;
    private DefaultTableModel userTableModel;
    private JTable userTable;
    private DefaultListModel<String> categoryListModel;
    private JList<String> categoryList;

    // Summary cards labels
    private JLabel totalBooksLabel;
    private JLabel totalUsersLabel;
    private JLabel totalCategoriesLabel;
    
    public ManagerDashboard(Manager manager) {
        this.manager = manager;
        this.bookService = new BookService();
        this.categoryService = new CategoryService();
        this.userService = new UserService();
        
        setupUI();
        loadData();
    }
    
    private void setupUI() {
        PremiumTheme.apply();

        setTitle("Manager Dashboard - City Bookshop");
        setSize(1200, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Global Header Panel with Title and Logout
        JPanel headerPanel = createGlobalHeader();

        // Summary Cards Panel
        JPanel summaryPanel = createSummaryCardsPanel();

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tabbedPane.addTab("Books Management", createBooksPanel());
        tabbedPane.addTab("Categories", createCategoriesPanel());
        tabbedPane.addTab("Users", createUsersPanel());

        // Main container with summary cards
        JPanel mainContainer = new JPanel(new BorderLayout(0, 10));
        mainContainer.setBackground(PremiumTheme.BG);
        mainContainer.add(summaryPanel, BorderLayout.NORTH);
        mainContainer.add(tabbedPane, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(headerPanel, BorderLayout.NORTH);
        add(mainContainer, BorderLayout.CENTER);

        setVisible(true);
    }

    /**
     * Creates the global header with professional layout
     */
    private JPanel createGlobalHeader() {
        GradientPanel headerPanel = new GradientPanel(new Color(15, 23, 42), new Color(30, 64, 175));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setPreferredSize(new Dimension(1200, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));

        // LEFT - Brand
        JLabel titleLabel = new JLabel("City Bookshop  •  Manager Console");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));

        // RIGHT - User + Logout
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightPanel.setOpaque(false);

        JLabel welcomeLabel = new JLabel("Welcome, " + manager.getUsername() + " (MANAGER)");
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

    /**
     * Creates the summary cards panel showing total counts
     */
    private JPanel createSummaryCardsPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        panel.setOpaque(true);
        panel.setBackground(PremiumTheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Books Card
        JLabel[] out = new JLabel[1];
        JPanel booksCard = createSummaryCard("Total Books", "0", PremiumTheme.ACCENT_2, out);
        totalBooksLabel = out[0];

        // Users Card
        out = new JLabel[1];
        JPanel usersCard = createSummaryCard("Total Users", "0", PremiumTheme.SUCCESS, out);
        totalUsersLabel = out[0];

        // Categories Card
        out = new JLabel[1];
        JPanel categoriesCard = createSummaryCard("Total Categories", "0", PremiumTheme.WARNING, out);
        totalCategoriesLabel = out[0];

        panel.add(booksCard);
        panel.add(usersCard);
        panel.add(categoriesCard);

        return panel;
    }

    /**
     * Creates a single summary card
     */
    private JPanel createSummaryCard(String title, String count, Color accentColor, JLabel[] outCountLabel) {
    RoundedPanel card = new RoundedPanel(18);
    card.setPreferredSize(new Dimension(260, 130)); // little taller to avoid clipping
    card.setBackground(PremiumTheme.SURFACE);
    card.setLayout(new BorderLayout());

    // Premium shadow + padding + (optional) top accent line instead of left strip
    card.setBorder(BorderFactory.createCompoundBorder(
    new ShadowBorder(18, new Color(0, 0, 0, 140), 10, 6, 10, 10, 10),
    BorderFactory.createEmptyBorder(14, 18, 14, 18)
));

    JPanel content = new JPanel();
    content.setOpaque(false);
    content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

    JLabel titleLabel = new JLabel(title);
    titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
    titleLabel.setForeground(PremiumTheme.MUTED);

    JLabel countLabel = new JLabel(count);
    countLabel.setFont(new Font("Segoe UI", Font.BOLD, 34)); // slightly bigger
    countLabel.setForeground(PremiumTheme.TEXT);

    // return the label reference to the caller (used for live updates)
    if (outCountLabel != null && outCountLabel.length > 0) {
        outCountLabel[0] = countLabel;
    }

    content.add(titleLabel);
    content.add(Box.createVerticalStrut(8));
    content.add(countLabel);
    content.add(Box.createVerticalStrut(4)); // prevents bottom cut in some look&feels

    card.add(content, BorderLayout.CENTER);
    return card;
}


    /**
     * Updates all summary card counts
     */
    private void updateSummaryCards() {
        totalBooksLabel.setText(String.valueOf(bookService.getAllBooks().size()));
        totalUsersLabel.setText(String.valueOf(userService.getAllUsers().size()));
        totalCategoriesLabel.setText(String.valueOf(categoryService.getAllCategories().size()));
    }
    
    private JPanel createBooksPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PremiumTheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        // Search Panel with Real-time Search
        JPanel searchPanel = new RoundedPanel(16);
        searchPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchPanel.setBackground(PremiumTheme.SURFACE);
        searchPanel.setBorder(BorderFactory.createCompoundBorder(
        new ShadowBorder(18, new Color(0, 0, 0, 140), 10, 6, 10, 10, 10),
        BorderFactory.createEmptyBorder(14, 18, 14, 18)
        ));

        JLabel searchLabel = new JLabel("Search:");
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

        // Book Table with Low Stock Alert
        String[] columnNames = {"ID", "Title", "Author", "Category", "Price", "Stock", "Status"};
        bookTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(bookTableModel);
        PremiumTheme.styleTable(bookTable);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        PremiumTheme.styleTable(bookTable);

        // Apply Low Stock Alert Renderer
        bookTable.setDefaultRenderer(Object.class, new LowStockCellRenderer());

        // Add TableRowSorter for filtering
        bookTableSorter = new TableRowSorter<>(bookTableModel);
        bookTable.setRowSorter(bookTableSorter);

        JScrollPane scrollPane = new JScrollPane(bookTable);

        // Button Panel with Modern Styling
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setOpaque(true);
        buttonPanel.setBackground(PremiumTheme.BG);

        JButton addButton = PremiumTheme.successButton("Add Book");
        JButton editButton = PremiumTheme.primaryButton("Edit Book");
        JButton deleteButton = PremiumTheme.dangerButton("Delete Book");
        JButton viewButton = PremiumTheme.ghostButton("View Details");
        JButton refreshButton = PremiumTheme.ghostButton("Refresh");

        addButton.addActionListener(e -> showAddBookDialog());
        editButton.addActionListener(e -> showEditBookDialog());
        deleteButton.addActionListener(e -> deleteSelectedBook());
        viewButton.addActionListener(e -> showBookDetails());
        refreshButton.addActionListener(e -> {
            loadBooks();
            updateSummaryCards();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(viewButton);
        buttonPanel.add(refreshButton);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Legacy flat button builder removed. Use PremiumTheme.primaryButton/successButton/dangerButton/ghostButton instead.

    /**
     * Custom cell renderer for low stock alert highlighting
     */
    private class LowStockCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                                                       boolean isSelected, boolean hasFocus,
                                                       int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            // Get stock value from column 5 (Stock column)
            Object stockObj = table.getValueAt(row, 5);
            int stock = 0;
            if (stockObj instanceof Integer) {
                stock = (Integer) stockObj;
            } else if (stockObj instanceof String) {
                try {
                    stock = Integer.parseInt(stockObj.toString());
                } catch (NumberFormatException e) {
                    stock = 0;
                }
            }

            // Apply low stock highlighting (dark mode friendly)
            if (!isSelected) {
                if (stock < 5 && stock > 0) {
                    c.setBackground(new Color(45, 36, 18)); // warm dark amber
                    c.setForeground(new Color(253, 230, 138));
                } else if (stock == 0) {
                    c.setBackground(new Color(51, 23, 23)); // warm dark red
                    c.setForeground(new Color(254, 202, 202));
                } else {
                    c.setBackground(PremiumTheme.SURFACE);
                    c.setForeground(PremiumTheme.TEXT);
                }
            }

            // Add warning icon for stock column when low
            if (column == 5 && stock < 5 && stock >= 0) {
                String warningIcon = stock == 0 ? "❌ " : "⚠️ ";
                setText(warningIcon + value);
            }

            setFont(new Font("Segoe UI", Font.PLAIN, 12));
            return c;
        }
    }
    
    private JPanel createCategoriesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PremiumTheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        categoryListModel = new DefaultListModel<>();
        categoryList = new JList<>(categoryListModel);
        categoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        categoryList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        categoryList.setBackground(PremiumTheme.SURFACE);
        categoryList.setForeground(PremiumTheme.TEXT);
        categoryList.setSelectionBackground(PremiumTheme.SELECTION);
        categoryList.setSelectionForeground(Color.WHITE);
        categoryList.setFixedCellHeight(35);
        categoryList.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        JScrollPane scrollPane = new JScrollPane(categoryList);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(PremiumTheme.BG);

        JButton addButton = PremiumTheme.successButton("Add Category");
        JButton editButton = PremiumTheme.primaryButton("Edit Category");
        JButton deleteButton = PremiumTheme.dangerButton("Delete Category");
        JButton refreshButton = PremiumTheme.ghostButton("Refresh");

        addButton.addActionListener(e -> {
            showAddCategoryDialog();
            updateSummaryCards();
        });
        editButton.addActionListener(e -> showEditCategoryDialog());
        deleteButton.addActionListener(e -> {
            deleteSelectedCategory();
            updateSummaryCards();
        });
        refreshButton.addActionListener(e -> {
            loadCategories();
            updateSummaryCards();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        JLabel headerLabel = new JLabel("Categories List");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        headerLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        headerLabel.setForeground(PremiumTheme.TEXT);

        panel.add(headerLabel, BorderLayout.NORTH);
        panel.add(PremiumTheme.card(scrollPane, 10), BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(PremiumTheme.BG);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String[] columnNames = {"Username", "Role"};
        userTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        userTable = new JTable(userTableModel);
        PremiumTheme.styleTable(userTable);
        JScrollPane scrollPane = new JScrollPane(userTable);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttonPanel.setBackground(PremiumTheme.BG);

        JButton addButton = PremiumTheme.successButton("Add User");
        JButton editButton = PremiumTheme.primaryButton("Edit User");
        JButton deleteButton = PremiumTheme.dangerButton("Delete User");
        JButton refreshButton = PremiumTheme.ghostButton("Refresh");

        addButton.addActionListener(e -> {
            showAddUserDialog();
            updateSummaryCards();
        });
        editButton.addActionListener(e -> showEditUserDialog());
        deleteButton.addActionListener(e -> {
            deleteSelectedUser();
            updateSummaryCards();
        });
        refreshButton.addActionListener(e -> {
            loadUsers();
            updateSummaryCards();
        });

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void loadData() {
        loadBooks();
        loadCategories();
        loadUsers();
        updateSummaryCards();
    }
    
    private void loadBooks() {
        bookTableModel.setRowCount(0);
        for (Book book : bookService.getAllBooks()) {
            bookTableModel.addRow(new Object[]{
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
    
    private void loadCategories() {
        categoryListModel.clear();
        for (Category category : categoryService.getAllCategories()) {
            categoryListModel.addElement(category.getCategoryName());
        }
    }
    
    private void loadUsers() {
        userTableModel.setRowCount(0);
        for (User user : userService.getAllUsers()) {
            userTableModel.addRow(new Object[]{
                user.getUsername(),
                user.getUserType()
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

    private void showAddBookDialog() {
        JDialog dialog = new JDialog(this, "Add Book", true);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JTextField titleField = new JTextField();
        JTextField authorField = new JTextField();
        JComboBox<String> categoryCombo = new JComboBox<>();
        for (Category cat : categoryService.getAllCategories()) {
            categoryCombo.addItem(cat.getCategoryName());
        }
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();
        
        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);
        dialog.add(new JLabel("Author:"));
        dialog.add(authorField);
        dialog.add(new JLabel("Category:"));
        dialog.add(categoryCombo);
        dialog.add(new JLabel("Price:"));
        dialog.add(priceField);
        dialog.add(new JLabel("Stock:"));
        dialog.add(stockField);
        
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                String title = titleField.getText();
                String author = authorField.getText();
                String category = (String) categoryCombo.getSelectedItem();
                double price = Double.parseDouble(priceField.getText());
                int stock = Integer.parseInt(stockField.getText());
                
                if (title.isEmpty() || author.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Please fill all fields", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String bookId = bookService.getNextBookId();
                Book newBook = new Book(bookId, title, author, category, price, stock);
                bookService.addBook(newBook, this.manager);
                JOptionPane.showMessageDialog(dialog, "Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBooks();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid price or stock value", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveButton);
        dialog.add(cancelButton);
        
        dialog.setVisible(true);
    }
    
    private void showEditBookDialog() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to edit", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) bookTableModel.getValueAt(selectedRow, 0);
        Book book = bookService.findBookById(bookId);
        
        if (book == null) {
            JOptionPane.showMessageDialog(this, "Book not found", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        JDialog dialog = new JDialog(this, "Edit Book", true);
        dialog.setLayout(new GridLayout(7, 2, 10, 10));
        dialog.setSize(400, 300);
        dialog.setLocationRelativeTo(this);
        
        JTextField titleField = new JTextField(book.getTitle());
        JTextField authorField = new JTextField(book.getAuthor());
        JComboBox<String> categoryCombo = new JComboBox<>();
        for (Category cat : categoryService.getAllCategories()) {
            categoryCombo.addItem(cat.getCategoryName());
        }
        categoryCombo.setSelectedItem(book.getCategory());
        JTextField priceField = new JTextField(String.valueOf(book.getPrice()));
        JTextField stockField = new JTextField(String.valueOf(book.getStockQuantity()));
        
        dialog.add(new JLabel("Title:"));
        dialog.add(titleField);
        dialog.add(new JLabel("Author:"));
        dialog.add(authorField);
        dialog.add(new JLabel("Category:"));
        dialog.add(categoryCombo);
        dialog.add(new JLabel("Price:"));
        dialog.add(priceField);
        dialog.add(new JLabel("Stock:"));
        dialog.add(stockField);
        
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> {
            try {
                book.setTitle(titleField.getText());
                book.setAuthor(authorField.getText());
                book.setCategory((String) categoryCombo.getSelectedItem());
                book.setPrice(Double.parseDouble(priceField.getText()));
                book.setStockQuantity(Integer.parseInt(stockField.getText()));

                bookService.updateBook(book, this.manager);
                JOptionPane.showMessageDialog(dialog, "Book updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                loadBooks();
                dialog.dispose();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid price or stock value", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        
        cancelButton.addActionListener(e -> dialog.dispose());
        
        dialog.add(saveButton);
        dialog.add(cancelButton);
        
        dialog.setVisible(true);
    }
    
    private void deleteSelectedBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) bookTableModel.getValueAt(selectedRow, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this book?",
                                                    "Confirm Delete", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            bookService.deleteBook(bookId, this.manager);
            JOptionPane.showMessageDialog(this, "Book deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
        }
    }
    
    private void showBookDetails() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a book", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String bookId = (String) bookTableModel.getValueAt(selectedRow, 0);
        Book book = bookService.findBookById(bookId);
        
        if (book != null) {
            String details = String.format(
                "Book ID: %s\nTitle: %s\nAuthor: %s\nCategory: %s\nPrice: $%.2f\nStock: %d\nStatus: %s",
                book.getBookId(), book.getTitle(), book.getAuthor(), book.getCategory(),
                book.getPrice(), book.getStockQuantity(), book.isInStock() ? "In Stock" : "Out of Stock"
            );
            JOptionPane.showMessageDialog(this, details, "Book Details", JOptionPane.INFORMATION_MESSAGE);
        }
    }
    
    private void showAddCategoryDialog() {
        String categoryName = JOptionPane.showInputDialog(this, "Enter category name:", "Add Category", JOptionPane.PLAIN_MESSAGE);
        
        if (categoryName != null && !categoryName.trim().isEmpty()) {
            String categoryId = "CAT" + System.currentTimeMillis();
            Category newCategory = new Category(categoryId, categoryName.trim());
            categoryService.addCategory(newCategory);
            JOptionPane.showMessageDialog(this, "Category added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadCategories();
        }
    }
    
    private void showAddUserDialog() {
        JDialog dialog = new JDialog(this, "Add User", true);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField();
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Cashier", "Manager"});

        dialog.add(new JLabel("Username (3+ chars):"));
        dialog.add(usernameField);
        dialog.add(new JLabel("Password (6+ chars):"));
        dialog.add(passwordField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Role:"));
        dialog.add(roleCombo);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            String email = emailField.getText().trim();
            String role = (String) roleCombo.getSelectedItem();

            // Validate inputs
            if (username.isEmpty() || password.isEmpty() || email.isEmpty()) {
                JOptionPane.showMessageDialog(dialog,
                    "All fields are required!",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                // Generate proper user ID
                String userType = "Manager".equals(role) ? "MANAGER" : "CASHIER";
                String userId = userService.getNextUserId(userType);

                // Create user object (validation happens in constructor)
                User newUser;
                if ("Manager".equals(role)) {
                    newUser = new Manager(userId, username, password, username, email);
                } else {
                    newUser = new Cashier(userId, username, password, username, email);
                }

                // Use secure method with RBAC
                boolean success = userService.addUser(newUser, this.manager);

                if (success) {
                    // SUCCESS MESSAGE
                    JOptionPane.showMessageDialog(dialog,
                        "User '" + username + "' created successfully!\n" +
                        "User ID: " + userId + "\n" +
                        "Role: " + role,
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadUsers();
                    dialog.dispose();
                } else {
                    // FAILURE MESSAGE (username exists)
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to create user.\n" +
                        "Username '" + username + "' already exists.\n" +
                        "Please choose a different username.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (IllegalArgumentException ex) {
                // VALIDATION ERROR MESSAGE
                JOptionPane.showMessageDialog(dialog,
                    "Validation Error:\n" + ex.getMessage() + "\n\n" +
                    "Requirements:\n" +
                    "- Username: At least 3 characters (letters, numbers, underscore only)\n" +
                    "- Password: At least 6 characters\n" +
                    "- Email: Valid email format (e.g., user@example.com)",
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (SecurityException ex) {
                // PERMISSION ERROR MESSAGE
                JOptionPane.showMessageDialog(dialog,
                    "Permission Denied:\n" + ex.getMessage(),
                    "Security Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                // UNEXPECTED ERROR MESSAGE
                JOptionPane.showMessageDialog(dialog,
                    "Unexpected error occurred:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.add(saveButton);
        dialog.add(cancelButton);

        dialog.setVisible(true);
    }

    private void showEditUserDialog() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a user to edit",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = (String) userTableModel.getValueAt(selectedRow, 0);
        User user = userService.findUserByUsername(username);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                "User not found",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Prevent editing admin user
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            JOptionPane.showMessageDialog(this,
                "The admin user cannot be edited.\n" +
                "This is a security measure to protect system access.",
                "Cannot Edit Admin",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog(this, "Edit User", true);
        dialog.setLayout(new GridLayout(5, 2, 10, 10));
        dialog.setSize(400, 220);
        dialog.setLocationRelativeTo(this);

        JTextField usernameField = new JTextField(user.getUsername());
        usernameField.setEditable(false); // Username cannot be changed
        JPasswordField passwordField = new JPasswordField();
        JTextField emailField = new JTextField(user.getEmail());
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"Cashier", "Manager"});
        roleCombo.setSelectedItem(user.getUserType().equals("MANAGER") ? "Manager" : "Cashier");
        roleCombo.setEnabled(false); // Role cannot be changed

        dialog.add(new JLabel("Username:"));
        dialog.add(usernameField);
        dialog.add(new JLabel("New Password (leave empty to keep current):"));
        dialog.add(passwordField);
        dialog.add(new JLabel("Email:"));
        dialog.add(emailField);
        dialog.add(new JLabel("Role:"));
        dialog.add(roleCombo);

        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            String newPassword = new String(passwordField.getPassword());
            String email = emailField.getText().trim();

            try {
                // Update email
                if (!email.isEmpty()) {
                    user.setEmail(email);
                }

                // Update password if provided
                if (!newPassword.isEmpty()) {
                    if (newPassword.length() < 6) {
                        JOptionPane.showMessageDialog(dialog,
                            "Password must be at least 6 characters long",
                            "Validation Error",
                            JOptionPane.ERROR_MESSAGE);
                        return;
                    }
                    user.setPassword(newPassword);
                }

                // Use secure method with RBAC
                boolean success = userService.updateUser(user, this.manager);

                if (success) {
                    JOptionPane.showMessageDialog(dialog,
                        "User '" + user.getUsername() + "' updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadUsers();
                    dialog.dispose();
                } else {
                    JOptionPane.showMessageDialog(dialog,
                        "Failed to update user.\n" +
                        "Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Validation Error:\n" + ex.getMessage(),
                    "Validation Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Permission Denied:\n" + ex.getMessage(),
                    "Security Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog,
                    "Unexpected error occurred:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        dialog.add(saveButton);
        dialog.add(cancelButton);

        dialog.setVisible(true);
    }

    private void deleteSelectedUser() {
        int selectedRow = userTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a user to delete",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        String username = (String) userTableModel.getValueAt(selectedRow, 0);
        User user = userService.findUserByUsername(username);

        if (user == null) {
            JOptionPane.showMessageDialog(this,
                "User not found",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Prevent deleting admin user (safety check in UI)
        if ("admin".equalsIgnoreCase(user.getUsername())) {
            JOptionPane.showMessageDialog(this,
                "The admin user cannot be deleted.\n" +
                "This user is required for system access.",
                "Cannot Delete Admin",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete user '" + username + "'?\n\n" +
            "User ID: " + user.getUserId() + "\n" +
            "Role: " + user.getUserType() + "\n\n" +
            "This action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userService.deleteUser(user.getUserId(), this.manager);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "User '" + username + "' deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadUsers();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to delete user.\n" +
                        "Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this,
                    "Error:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (SecurityException ex) {
                JOptionPane.showMessageDialog(this,
                    "Permission Denied:\n" + ex.getMessage(),
                    "Security Error",
                    JOptionPane.ERROR_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Unexpected error occurred:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void showEditCategoryDialog() {
        String selected = categoryList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a category to edit",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Category category = categoryService.findCategoryByName(selected);
        if (category == null) {
            JOptionPane.showMessageDialog(this,
                "Category not found",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        String newName = JOptionPane.showInputDialog(this,
            "Edit category name:",
            category.getCategoryName());

        if (newName != null && !newName.trim().isEmpty()) {
            try {
                category.setCategoryName(newName.trim());
                boolean success = categoryService.updateCategory(category);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Category updated successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadCategories();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to update category.\n" +
                        "Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error updating category:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void deleteSelectedCategory() {
        String selected = categoryList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a category to delete",
                "No Selection",
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        Category category = categoryService.findCategoryByName(selected);
        if (category == null) {
            JOptionPane.showMessageDialog(this,
                "Category not found",
                "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete category '" + selected + "'?\n\n" +
            "Warning: Books in this category will not be deleted,\n" +
            "but their category reference will become invalid.\n\n" +
            "This action cannot be undone.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = categoryService.deleteCategory(category.getCategoryId());

                if (success) {
                    JOptionPane.showMessageDialog(this,
                        "Category '" + selected + "' deleted successfully!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE);
                    loadCategories();
                } else {
                    JOptionPane.showMessageDialog(this,
                        "Failed to delete category.\n" +
                        "Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                    "Error deleting category:\n" + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
        }
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", 
                                                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new LoginWindow();
        }
    }
}
