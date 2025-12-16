package controllers;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import models.Cart;
import models.Transaction;
import utils.Connect;

public class TransactionController {

    private static TransactionController instance;
    private Connect con = Connect.getInstance();

    public static TransactionController getInstance() {
        if (instance == null) instance = new TransactionController();
        return instance;
    }

    public String checkout(int userId, double currentBalance, double discount) {
        CartController cc = CartController.getInstance();
        Vector<Cart> cartList = cc.getUserCart(userId);

        if (cartList.isEmpty()) return "Cart is empty!";

        // Hitung Total
        double totalPrice = 0;
        for (Cart c : cartList) {
            totalPrice += (c.getProductPrice() * c.getQuantity());
        }
        
        // Kurangi Diskon (Total tidak boleh minus)
        double finalPrice = totalPrice - discount;
        if (finalPrice < 0) finalPrice = 0;

        // Validasi Saldo (Pake Final Price)
        if (currentBalance < finalPrice) {
            return "Insufficient balance! Total: " + finalPrice + ", Your Balance: " + currentBalance;
        }

        // ... (SISA KODE SAMA: Insert Header, Detail, Update Stock) ...
        // Insert Header
        String date = new java.sql.Date(System.currentTimeMillis()).toString();
        String headerQuery = String.format("INSERT INTO transaction_headers (user_id, transaction_date, status) VALUES (%d, '%s', 'Pending')", userId, date);
        con.execUpdate(headerQuery);
        
        int transactionId = getLastTransactionId(userId);

        for (Cart c : cartList) {
            String detailQuery = String.format("INSERT INTO transaction_details (transaction_id, product_id, quantity) VALUES (%d, %d, %d)", transactionId, c.getProductId(), c.getQuantity());
            con.execUpdate(detailQuery);

            String stockQuery = String.format("UPDATE products SET product_stock = product_stock - %d WHERE product_id = %d", c.getQuantity(), c.getProductId());
            con.execUpdate(stockQuery);
        }

        // Potong Saldo User (Pake Final Price)
        double newBalance = currentBalance - finalPrice;
        String balanceQuery = String.format("UPDATE users SET user_balance = %f WHERE user_id = %d", newBalance, userId);
        con.execUpdate(balanceQuery);

        // Kosongkan Keranjang
        String clearCartQuery = String.format("DELETE FROM carts WHERE user_id = %d", userId);
        con.execUpdate(clearCartQuery);

        return "Success";
    }
    
    public Vector<Transaction> getAllTransactions() {
        Vector<Transaction> list = new Vector<>();
        String query = "SELECT * FROM transaction_headers";
        ResultSet rs = con.execQuery(query);
        try {
            while (rs != null && rs.next()) {
                list.add(new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("user_id"),
                    rs.getInt("courier_id"),
                    rs.getString("transaction_date"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // === 2. GET TRANSACTIONS BY COURIER (Untuk Courier) ===
    public Vector<Transaction> getCourierTransactions(int courierId) {
        Vector<Transaction> list = new Vector<>();
        String query = "SELECT * FROM transaction_headers WHERE courier_id = " + courierId;
        ResultSet rs = con.execQuery(query);
        try {
            while (rs != null && rs.next()) {
                list.add(new Transaction(
                    rs.getInt("transaction_id"),
                    rs.getInt("user_id"),
                    rs.getInt("courier_id"),
                    rs.getString("transaction_date"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    // === 3. GET ALL COURIERS (Untuk Dropdown di Admin) ===
    public Vector<String> getAllCouriers() {
        Vector<String> couriers = new Vector<>();
        // Ambil user yang role-nya 'Courier'
        String query = "SELECT user_id, user_name FROM users WHERE user_role = 'Courier'";
        ResultSet rs = con.execQuery(query);
        try {
            while (rs != null && rs.next()) {
                // Format: "ID - Name" (contoh: "5 - Budi") agar mudah diambil ID-nya nanti
                couriers.add(rs.getInt("user_id") + " - " + rs.getString("user_name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return couriers;
    }

    // === 4. ASSIGN COURIER (Fitur Admin) ===
    public void assignCourier(int transactionId, int courierId) {
        String query = String.format("UPDATE transaction_headers SET courier_id = %d, status = 'In Progress' WHERE transaction_id = %d", 
                courierId, transactionId);
        con.execUpdate(query);
    }

    // === 5. UPDATE STATUS (Fitur Courier) ===
    public void updateStatus(int transactionId, String newStatus) {
        String query = String.format("UPDATE transaction_headers SET status = '%s' WHERE transaction_id = %d", 
                newStatus, transactionId);
        con.execUpdate(query);
    }

    private int getLastTransactionId(int userId) {
        String query = "SELECT MAX(transaction_id) as last_id FROM transaction_headers WHERE user_id = " + userId;
        ResultSet rs = con.execQuery(query);
        try {
            if (rs.next()) return rs.getInt("last_id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }
    
    public double checkPromo(String promoCode) {
        String query = String.format("SELECT promo_discount FROM promos WHERE promo_code = '%s'", promoCode);
        ResultSet rs = con.execQuery(query);
        try {
            if (rs != null && rs.next()) {
                return rs.getDouble("promo_discount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Kode tidak ditemukan
    }
    
}