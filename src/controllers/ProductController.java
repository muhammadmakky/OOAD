package controllers;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import models.Product;
import utils.Connect;

public class ProductController {

    private static ProductController instance;
    private Connect con = Connect.getInstance();

    public static ProductController getInstance() {
        if (instance == null) instance = new ProductController();
        return instance;
    }

    // Mengambil semua produk untuk ditampilkan di tabel
    public Vector<Product> getAllProducts() {
        Vector<Product> products = new Vector<>();
        String query = "SELECT * FROM products";
        ResultSet rs = con.execQuery(query);

        try {
            while (rs != null && rs.next()) {
                products.add(new Product(
                    rs.getInt("product_id"),
                    rs.getString("product_name"),
                    rs.getDouble("product_price"),
                    rs.getInt("product_stock")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return products;
    }

    // Fitur Admin: Update Stock
    // Validasi: Stock tidak boleh negatif
    public String updateStock(int productId, int newStock) {
        if (newStock < 0) {
            return "Stock cannot be negative.";
        }
        
        String query = String.format("UPDATE products SET product_stock = %d WHERE product_id = %d", newStock, productId);
        con.execUpdate(query);
        return "Success";
    }
}