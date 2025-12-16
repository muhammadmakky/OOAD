package models;

public class Transaction {
    private int transactionId;
    private int userId;
    private int courierId;
    private String transactionDate;
    private String status;

    public Transaction(int transactionId, int userId, int courierId, String transactionDate, String status) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.courierId = courierId;
        this.transactionDate = transactionDate;
        this.status = status;
    }

    // Getters
    public int getTransactionId() { return transactionId; }
    public int getUserId() { return userId; }
    public int getCourierId() { return courierId; }
    public String getTransactionDate() { return transactionDate; }
    public String getStatus() { return status; }
}