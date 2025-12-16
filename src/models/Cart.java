package models;

public class Cart {
    private int userId;
    private int productId;
    private String productName; // Tambahan agar mudah ditampilkan
    private double productPrice; // Tambahan agar mudah dihitung total
    private int quantity;

    public Cart(int userId, int productId, String productName, double productPrice, int quantity) {
        this.userId = userId;
        this.productId = productId;
        this.productName = productName;
        this.productPrice = productPrice;
        this.quantity = quantity;
    }

    public int getUserId() { return userId; }
    public int getProductId() { return productId; }
    public String getProductName() { return productName; }
    public double getProductPrice() { return productPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}