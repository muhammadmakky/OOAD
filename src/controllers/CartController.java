package controllers;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import models.Cart;
import utils.Connect;

public class CartController {

    private static CartController instance;
    private Connect con = Connect.getInstance();

    public static CartController getInstance() {
        if (instance == null) instance = new CartController();
        return instance;
    }

    public String addToCart(int userId, int productId, int quantity) {
        // 1. Validasi Input Dasar
        if (quantity <= 0) return "Quantity must be at least 1.";

        // 2. Cek Stok di Database (Real-time check)
        int currentStock = getProductStock(productId);
        if (currentStock == -1) return "Product not found.";
        
        // 3. Validasi Stok (Requirement: Must be between 1 and available stock)
        if (quantity > currentStock) {
            return "Quantity cannot exceed available stock (" + currentStock + ").";
        }

        // 4. Masukkan ke Database (Insert atau Update jika barang sudah ada di cart)
        if (isProductInCart(userId, productId)) {
            // Update quantity yang sudah ada
            String query = String.format("UPDATE carts SET quantity = quantity + %d WHERE user_id = %d AND product_id = %d", 
                    quantity, userId, productId);
            con.execUpdate(query);
        } else {
            // Insert baru
            String query = String.format("INSERT INTO carts (user_id, product_id, quantity) VALUES (%d, %d, %d)", 
                    userId, productId, quantity);
            con.execUpdate(query);
        }

        return "Success";
    }

 // === FITUR UPDATE CART (Sesuai Kriteria: Update Cart Item) ===
    public String updateCart(int userId, int productId, int newQty) {
        // 1. Validasi Basic
        if (newQty <= 0) return "Quantity must be at least 1.";

        // 2. Cek Stok (Harus <= Available Stock)
        int currentStock = getProductStock(productId);
        if (newQty > currentStock) {
            return "Quantity cannot exceed available stock (" + currentStock + ").";
        }

        // 3. Lakukan Update
        String query = String.format("UPDATE carts SET quantity = %d WHERE user_id = %d AND product_id = %d", 
                newQty, userId, productId);
        con.execUpdate(query);
        
        return "Success";
    }

    // === FITUR REMOVE FROM CART ===
    public void deleteCartItem(int userId, int productId) {
        String query = String.format("DELETE FROM carts WHERE user_id = %d AND product_id = %d", userId, productId);
        con.execUpdate(query);
    }
    
    private int getProductStock(int productId) {
        String query = "SELECT product_stock FROM products WHERE product_id = " + productId;
        ResultSet rs = con.execQuery(query);
        try {
            if (rs.next()) return rs.getInt("product_stock");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Error code
    }

    private boolean isProductInCart(int userId, int productId) {
        String query = String.format("SELECT * FROM carts WHERE user_id = %d AND product_id = %d", userId, productId);
        ResultSet rs = con.execQuery(query);
        try {
            return (rs != null && rs.next());
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    // Untuk mengambil semua isi keranjang user (Nanti dipakai di halaman Checkout)
    public Vector<Cart> getUserCart(int userId) {
        Vector<Cart> cartList = new Vector<>();
        String query = String.format(
            "SELECT c.user_id, c.product_id, c.quantity, p.product_name, p.product_price " +
            "FROM carts c JOIN products p ON c.product_id = p.product_id " +
            "WHERE c.user_id = %d", userId);
            
        ResultSet rs = con.execQuery(query);
        try {
            while (rs != null && rs.next()) {
                cartList.add(new Cart(
                    rs.getInt("user_id"),
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("product_price"),
                    rs.getInt("quantity")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return cartList;
    }
}