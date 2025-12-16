package controllers;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;

import models.User;
import utils.Connect;

public class UserController {

    private Connect con = Connect.getInstance();

    // Singleton Pattern untuk Controller (Opsional, tapi rapi)
    private static UserController instance;
    public static UserController getInstance() {
        if (instance == null) instance = new UserController();
        return instance;
    }

    // === FITUR LOGIN ===
    // Mengembalikan objek User jika berhasil, null jika gagal
    public User login(String email, String password) {
        User loggedInUser = null;
        
        // Query database
        String query = String.format("SELECT * FROM users WHERE user_email = '%s' AND user_password = '%s'", email, password);
        ResultSet rs = con.execQuery(query);

        try {
            if (rs != null && rs.next()) {
                // Map data DB ke Object User
                loggedInUser = new User(
                    rs.getInt("user_id"),
                    rs.getString("user_name"),
                    rs.getString("user_email"),
                    rs.getString("user_password"),
                    rs.getString("user_phone"),
                    rs.getString("user_address"),
                    rs.getString("user_gender"),
                    rs.getString("user_role"),
                    rs.getDouble("user_balance")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loggedInUser;
    }

    // === FITUR REGISTER ===
    // Mengembalikan String pesan error. Jika kosong (""), berarti sukses.
    public String register(String name, String email, String password, String confirmPass, 
                           String phone, String address, String gender) {
        
        // 1. Validasi Name: Cannot be empty
        if (name.isEmpty()) return "Full Name cannot be empty.";

        // 2. Validasi Email: Must end with @gmail.com & Unique
        if (email.isEmpty()) return "Email must be filled.";
        if (!email.endsWith("@gmail.com")) return "Email must end with @gmail.com.";
        if (!isEmailUnique(email)) return "Email is already registered.";

        // 3. Validasi Password: Min 6 chars
        if (password.length() < 6) return "Password must be at least 6 characters.";
        
        // 4. Validasi Confirm Password: Must match Password
        if (!password.equals(confirmPass)) return "Confirm Password must match Password.";

        // 5. Validasi Phone: Numeric, 10-13 digits
        if (phone.isEmpty()) return "Phone must be filled.";
        if (!isNumeric(phone)) return "Phone must be numeric.";
        if (phone.length() < 10 || phone.length() > 13) return "Phone must be 10-13 digits.";

        // 6. Validasi Address: Must be filled
        if (address.isEmpty()) return "Address must be filled.";

        // 7. Validasi Gender: Must be chosen
        if (gender == null || gender.isEmpty()) return "Gender must be chosen.";

        // Jika lolos semua validasi, masukkan ke DB
        insertUser(name, email, password, phone, address, gender);
        return "Success";
    }

    public String topUp(int userId, double currentBalance, double amount) {
        // 1. Validasi Amount
        if (amount < 10000) { // Validasi Minimum 10,000 [Soal: Variable Amount]
            return "Minimum top up amount is 10,000.";
        }
        
        // 2. Hitung Saldo Baru
        double newBalance = currentBalance + amount;
        
        // 3. Update Database
        String query = String.format("UPDATE users SET user_balance = %f WHERE user_id = %d", newBalance, userId);
        con.execUpdate(query);
        
        return "Success";
    }

    private boolean isEmailUnique(String email) {
        String query = String.format("SELECT * FROM users WHERE user_email = '%s'", email);
        ResultSet rs = con.execQuery(query);
        try {
            return !(rs != null && rs.next()); // Return true jika tidak ada data
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean isNumeric(String str) {
        for (char c : str.toCharArray()) {
            if (!Character.isDigit(c)) return false;
        }
        return true;
    }

    private void insertUser(String name, String email, String password, String phone, String address, String gender) {
        // Default Role = Customer, Balance = 0
        String query = String.format(
            "INSERT INTO users (user_name, user_email, user_password, user_phone, user_address, user_gender, user_role, user_balance) " +
            "VALUES ('%s', '%s', '%s', '%s', '%s', '%s', 'Customer', 0)",
            name, email, password, phone, address, gender
        );
        con.execUpdate(query);
    }
    
    public String updateProfile(int userId, String newName, String newPhone, String newAddress) {
        // 1. Validasi Input (Sesuai Soal)
        if (newName.isEmpty()) return "Name cannot be empty.";
        
        if (newPhone.isEmpty()) return "Phone cannot be empty.";
        if (!isNumeric(newPhone)) return "Phone must be numeric.";
        if (newPhone.length() < 10 || newPhone.length() > 13) return "Phone must be 10-13 digits.";

        if (newAddress.isEmpty()) return "Address cannot be empty.";

        // 2. Update Database
        String query = String.format("UPDATE users SET user_name = '%s', user_phone = '%s', user_address = '%s' WHERE user_id = %d", 
                newName, newPhone, newAddress, userId);
        con.execUpdate(query);
        
        return "Success";
    }
}