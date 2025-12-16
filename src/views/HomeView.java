package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controllers.CartController;
import controllers.ProductController;
import controllers.UserController; // Import baru untuk Top Up
import models.Product;
import models.User;

public class HomeView extends JFrame implements ActionListener {

    private User currentUser;
    
    // UI Components
    private JLabel welcomeLbl, balanceLbl;
    private JTable productTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    private JButton logoutBtn, viewCartBtn, manageTransBtn, topUpBtn; // Tambah topUpBtn
    
    // Components Customer (Add to Cart)
    private JLabel qtyLbl;
    private JSpinner qtySpinner;
    private JButton addToCartBtn;
    
    // Components Admin (Edit Stock)
    private JButton updateStockBtn;
    private JLabel stockLbl;
    private JSpinner stockSpinner;

    // Panels
    private JPanel topPanel, centerPanel, actionPanel;
    private JButton editProfileBtn;

    public HomeView(User user) {
        this.currentUser = user;
        init();
    }

    private void init() {
        setTitle("JoymarKet - Dashboard");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ===========================
        // 1. TOP PANEL
        // ===========================
        topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Kiri: Info User
        JPanel infoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        welcomeLbl = new JLabel("Welcome, " + currentUser.getUserName() + " (" + currentUser.getUserRole() + ")");
        welcomeLbl.setFont(new Font("Arial", Font.BOLD, 16));
        
        infoPanel.add(welcomeLbl);
        
        // Tampilkan Balance & Tombol Top Up jika Customer
        if (currentUser.getUserRole().equals("Customer")) {
            infoPanel.add(new JLabel(" | ")); // Separator
            balanceLbl = new JLabel("Balance: Rp " + (long)currentUser.getUserBalance()); // Cast ke long biar rapi
            infoPanel.add(balanceLbl);
            
            topUpBtn = new JButton("+ Top Up");
            topUpBtn.setMargin(new Insets(2, 5, 2, 5)); // Perkecil ukuran tombol
            topUpBtn.addActionListener(this);
            infoPanel.add(topUpBtn);
        }

        // Kanan: Navigasi
        JPanel navPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        
        if (currentUser.getUserRole().equals("Customer")) {
            viewCartBtn = new JButton("View Cart");
            viewCartBtn.addActionListener(this);
            navPanel.add(viewCartBtn);
        } else {
            // Admin & Courier punya akses ke Transactions
            manageTransBtn = new JButton("Transactions");
            manageTransBtn.addActionListener(this);
            navPanel.add(manageTransBtn);
        }
        
        editProfileBtn = new JButton("Edit Profile");
        editProfileBtn.addActionListener(this);
        navPanel.add(editProfileBtn);

        logoutBtn = new JButton("Logout");
        logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(this);
        navPanel.add(logoutBtn);

        topPanel.add(infoPanel, BorderLayout.WEST);
        topPanel.add(navPanel, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // ===========================
        // 2. CENTER PANEL (Table)
        // ===========================
        centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createTitledBorder("Product List"));

        String[] columns = {"ID", "Name", "Price", "Stock"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        productTable = new JTable(tableModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        loadProductData();

        scrollPane = new JScrollPane(productTable);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // ===========================
        // 3. BOTTOM PANEL (Action)
        // ===========================
        actionPanel = new JPanel(new FlowLayout());

        if (currentUser.getUserRole().equals("Customer")) {
            // --- CUSTOMER ACTIONS ---
            qtyLbl = new JLabel("Quantity:");
            qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            addToCartBtn = new JButton("Add to Cart");
            addToCartBtn.addActionListener(this);

            actionPanel.add(qtyLbl);
            actionPanel.add(qtySpinner);
            actionPanel.add(addToCartBtn);
            
        } else if (currentUser.getUserRole().equals("Admin")) {
            // --- ADMIN ACTIONS (Update Stock) ---
            stockLbl = new JLabel("New Stock Value:");
            stockSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 1)); // Min 0 [Soal: Stock cannot be negative]
            updateStockBtn = new JButton("Update Stock");
            updateStockBtn.addActionListener(this);
            
            actionPanel.add(stockLbl);
            actionPanel.add(stockSpinner);
            actionPanel.add(updateStockBtn);
        }
        
        add(actionPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void loadProductData() {
        tableModel.setRowCount(0);
        ProductController pc = ProductController.getInstance();
        Vector<Product> products = pc.getAllProducts();

        for (Product p : products) {
            Vector<Object> row = new Vector<>();
            row.add(p.getProductId());
            row.add(p.getProductName());
            row.add(p.getProductPrice());
            row.add(p.getProductStock());
            tableModel.addRow(row);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == logoutBtn) {
            new LoginView();
            this.dispose();
        } 
        else if (e.getSource() == viewCartBtn) {
            new CartView(currentUser);
            this.dispose();
        }
        else if (e.getSource() == manageTransBtn) {
            new TransactionManageView(currentUser);
            this.dispose();
        }
        else if (e.getSource() == addToCartBtn) {
            handleAddToCart();
        }
        else if (e.getSource() == topUpBtn) {
            handleTopUp();
        }
        else if (e.getSource() == updateStockBtn) {
            handleUpdateStock();
        }
        else if (e.getSource() == editProfileBtn) {
            new EditProfileView(currentUser);
            this.dispose();
        }
    }

    // --- LOGIKA TOP UP (CUSTOMER) ---
    private void handleTopUp() {
        String input = JOptionPane.showInputDialog(this, "Enter amount to Top Up (Min 10,000):");
        if (input == null || input.isEmpty()) return;
        
        try {
            double amount = Double.parseDouble(input);
            UserController uc = UserController.getInstance();
            String res = uc.topUp(currentUser.getUserId(), currentUser.getUserBalance(), amount);
            
            if (res.equals("Success")) {
                JOptionPane.showMessageDialog(this, "Top Up Successful!");
                // Update tampilan saldo
                currentUser.setUserBalance(currentUser.getUserBalance() + amount);
                balanceLbl.setText("Balance: Rp " + (long)currentUser.getUserBalance());
            } else {
                JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // --- LOGIKA UPDATE STOCK (ADMIN) ---
    private void handleUpdateStock() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to update!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        int newStock = (int) stockSpinner.getValue();
        
        ProductController pc = ProductController.getInstance();
        String res = pc.updateStock(productId, newStock); // Pastikan ProductController punya method updateStock
        
        if (res.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Stock Updated!");
            loadProductData(); // Refresh tabel
        } else {
            JOptionPane.showMessageDialog(this, res, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAddToCart() {
        // Logika Add to Cart (sama seperti sebelumnya)
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product first!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        int quantity = (int) qtySpinner.getValue();
        CartController cc = CartController.getInstance();
        String result = cc.addToCart(currentUser.getUserId(), productId, quantity);

        if (result.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Product added to cart!");
            qtySpinner.setValue(1);
        } else {
            JOptionPane.showMessageDialog(this, result, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}