package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controllers.CartController;
import controllers.TransactionController;
import models.Cart;
import models.User;

public class CartView extends JFrame implements ActionListener {

    private User currentUser;
    
    // UI Components
    private JTable cartTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;
    
    private JLabel totalLbl, qtyLbl;
    private JSpinner qtySpinner;
    private JButton updateBtn, deleteBtn, checkoutBtn, backBtn;
    
    private JPanel bottomPanel, actionPanel, checkoutPanel;
    private JTextField promoTxt;
    private JLabel promoLbl;

    public CartView(User user) {
        this.currentUser = user;
        init();
    }

    private void init() {
        setTitle("JoymarKet - My Cart");
        setSize(800, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === TITLE ===
        JLabel title = new JLabel("Shopping Cart", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(title, BorderLayout.NORTH);

        // === TABLE SETUP ===
        String[] columns = {"Product ID", "Name", "Price", "Qty", "Subtotal"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        cartTable = new JTable(tableModel);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        cartTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && cartTable.getSelectedRow() != -1) {
                int qty = (int) tableModel.getValueAt(cartTable.getSelectedRow(), 3);
                qtySpinner.setValue(qty);
            }
        });

        // JANGAN PANGGIL loadCartData() DI SINI DULU!
        
        scrollPane = new JScrollPane(cartTable);
        add(scrollPane, BorderLayout.CENTER);

        // === BOTTOM AREA SETUP (Init komponen dulu) ===
        bottomPanel = new JPanel(new BorderLayout());

        // Panel Kiri
        actionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        qtyLbl = new JLabel("New Qty:");
        qtySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
        updateBtn = new JButton("Update Qty");
        deleteBtn = new JButton("Remove Item");
        
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);

        actionPanel.add(qtyLbl);
        actionPanel.add(qtySpinner);
        actionPanel.add(updateBtn);
        actionPanel.add(deleteBtn);

        checkoutPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        // --- TAMBAHAN PROMO INPUT ---
        promoLbl = new JLabel("Promo Code:");
        promoTxt = new JTextField(10); // Lebar 10 karakter

        totalLbl = new JLabel("Total: Rp 0");
        totalLbl.setFont(new Font("Arial", Font.BOLD, 14));

        checkoutBtn = new JButton("Checkout");
        backBtn = new JButton("Back");

        checkoutBtn.addActionListener(this);
        backBtn.addActionListener(this);

        checkoutPanel.add(promoLbl);
        checkoutPanel.add(promoTxt);
        checkoutPanel.add(totalLbl);
        checkoutPanel.add(checkoutBtn);
        checkoutPanel.add(backBtn);
        bottomPanel.add(actionPanel, BorderLayout.WEST);
        bottomPanel.add(checkoutPanel, BorderLayout.EAST);
        
        add(bottomPanel, BorderLayout.SOUTH);

        // === LOAD DATA (PINDAHKAN KE SINI) ===
        // Panggil ini SETELAH totalLbl sudah dibuat (new JLabel)
        loadCartData(); 

        setVisible(true);
    }

    private void loadCartData() {
        tableModel.setRowCount(0);
        CartController cc = CartController.getInstance();
        Vector<Cart> cartList = cc.getUserCart(currentUser.getUserId());
        
        double grandTotal = 0;

        for (Cart c : cartList) {
            double subtotal = c.getProductPrice() * c.getQuantity();
            grandTotal += subtotal;
            
            Vector<Object> row = new Vector<>();
            row.add(c.getProductId());
            row.add(c.getProductName());
            row.add(c.getProductPrice());
            row.add(c.getQuantity());
            row.add(subtotal);
            tableModel.addRow(row);
        }
        
        totalLbl.setText("Total: Rp " + grandTotal);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new HomeView(currentUser);
            this.dispose();
        } 
        else if (e.getSource() == updateBtn) {
            handleUpdate();
        } 
        else if (e.getSource() == deleteBtn) {
            handleDelete();
        } 
        else if (e.getSource() == checkoutBtn) {
            handleCheckout();
        }
    }

    private void handleUpdate() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to update!");
            return;
        }

        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        int newQty = (int) qtySpinner.getValue();

        CartController cc = CartController.getInstance();
        String result = cc.updateCart(currentUser.getUserId(), productId, newQty);

        if (result.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Cart updated!");
            loadCartData();
        } else {
            JOptionPane.showMessageDialog(this, result);
        }
    }

    private void handleDelete() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to remove!");
            return;
        }

        int productId = (int) tableModel.getValueAt(selectedRow, 0);
        
        CartController cc = CartController.getInstance();
        cc.deleteCartItem(currentUser.getUserId(), productId);
        
        JOptionPane.showMessageDialog(this, "Item removed!");
        loadCartData();
    }

    private void handleCheckout() {
        // Ambil Promo
        String promoCode = promoTxt.getText().trim();
        double discount = 0;

        TransactionController tc = TransactionController.getInstance();

        // Validasi Promo (Jika diisi)
        if (!promoCode.isEmpty()) {
            double promoVal = tc.checkPromo(promoCode);
            if (promoVal == -1) {
                // Syarat Soal: "If filled, must exist in DB."
                JOptionPane.showMessageDialog(this, "Invalid Promo Code!", "Error", JOptionPane.ERROR_MESSAGE);
                return; // Stop checkout
            }
            discount = promoVal;
            JOptionPane.showMessageDialog(this, "Promo Applied! Discount: Rp " + discount);
        }

        // Konfirmasi
        int choice = JOptionPane.showConfirmDialog(this, "Checkout now?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;

        // Panggil Controller dengan Diskon
        String result = tc.checkout(currentUser.getUserId(), currentUser.getUserBalance(), discount);

        if (result.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Checkout Successful!");

            // Update saldo memory (Hitung manual: Total Asli - Diskon)
            double totalCart = calculateTotal();
            double finalPrice = totalCart - discount;
            if (finalPrice < 0) finalPrice = 0;

            currentUser.setUserBalance(currentUser.getUserBalance() - finalPrice);

            new HomeView(currentUser);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, result, "Checkout Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    // Helper untuk mengambil total harga dari tabel
    private double calculateTotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            total += (double) tableModel.getValueAt(i, 4); // Kolom 4 = Subtotal
        }
        return total;
    }
}