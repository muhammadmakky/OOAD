package utils;

import java.sql.*;

public class Connect {
    private final String USERNAME = "root"; // Sesuaikan dengan user MySQL Anda
    private final String PASSWORD = "";     // Sesuaikan dengan password MySQL Anda
    private final String DATABASE = "joymarket_db";
    private final String HOST = "localhost:3306";
    private final String CONNECTION = String.format("jdbc:mysql://%s/%s", HOST, DATABASE);

    private Connection con;
    private Statement st;
    private static Connect instance;

    // Singleton Pattern agar koneksi tidak dibuat berulang-ulang
    public static Connect getInstance() {
        if (instance == null) {
            instance = new Connect();
        }
        return instance;
    }

    private Connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(CONNECTION, USERNAME, PASSWORD);
            st = con.createStatement();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Untuk mengambil data (SELECT) 
    public ResultSet execQuery(String query) {
        try {
            st.executeQuery(query);
            return st.getResultSet();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // Untuk manipulasi data (INSERT, UPDATE, DELETE) 
    public void execUpdate(String query) {
        try {
            st.executeUpdate(query);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Siapkan PreparedStatement (Opsional tapi disarankan untuk keamanan)
    public PreparedStatement prepareStatement(String query) {
    	PreparedStatement ps = null;
    	try {
			ps = con.prepareStatement(query);
		} catch (SQLException e) {
			e.printStackTrace();
		}
    	return ps;
    }
}