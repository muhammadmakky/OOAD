package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Vector;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import controllers.TransactionController;
import models.Transaction;
import models.User;

public class TransactionManageView extends JFrame implements ActionListener {

    private User currentUser;
    
    // UI Components
    private JTable transTable;
    private DefaultTableModel tableModel;
    private JButton backBtn, actionBtn;
    private JComboBox<String> actionCombo; // Dropdown untuk pilih Kurir atau Status
    private JLabel actionLbl;
    private JPanel bottomPanel;

    public TransactionManageView(User user) {
        this.currentUser = user;
        init();
    }

    private void init() {
        setTitle("Manage Transactions - " + currentUser.getUserRole());
        setSize(900, 500);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        
        // Judul
        JLabel titleLbl = new JLabel("Transaction Management", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 18));
        add(titleLbl, BorderLayout.NORTH);

        // === TABLE ===
        String[] cols = {"Trans ID", "User ID", "Date", "Courier ID", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        transTable = new JTable(tableModel);
        transTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(transTable), BorderLayout.CENTER);
        
        // Load data awal
        loadData();

        // === BOTTOM PANEL (Controls) ===
        bottomPanel = new JPanel(new FlowLayout());
        
        backBtn = new JButton("Back");
        backBtn.addActionListener(this);
        bottomPanel.add(backBtn);

        // LOGIKA TAMPILAN BERDASARKAN ROLE
        if (currentUser.getUserRole().equals("Admin")) {
            // Admin: Assign Courier
            bottomPanel.add(new JSeparator(SwingConstants.VERTICAL));
            
            actionLbl = new JLabel("Assign to Courier:");
            actionCombo = new JComboBox<>();
            loadCouriersToCombo(); // Isi dropdown dengan nama-nama kurir
            
            actionBtn = new JButton("Assign");
            actionBtn.addActionListener(this);
            
            bottomPanel.add(actionLbl);
            bottomPanel.add(actionCombo);
            bottomPanel.add(actionBtn);
            
        } 
        else if (currentUser.getUserRole().equals("Courier")) {
            // Courier: Update Status
            bottomPanel.add(new JSeparator(SwingConstants.VERTICAL));
            
            actionLbl = new JLabel("Update Status:");
            String[] statuses = {"Pending", "In Progress", "Delivered"};
            actionCombo = new JComboBox<>(statuses);
            
            actionBtn = new JButton("Update Status");
            actionBtn.addActionListener(this);
            
            bottomPanel.add(actionLbl);
            bottomPanel.add(actionCombo);
            bottomPanel.add(actionBtn);
        }

        add(bottomPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        TransactionController tc = TransactionController.getInstance();
        Vector<Transaction> list;

        if (currentUser.getUserRole().equals("Courier")) {
            // Courier hanya lihat tugas dia
            list = tc.getCourierTransactions(currentUser.getUserId());
        } else {
            // Admin lihat semua
            list = tc.getAllTransactions();
        }

        for (Transaction t : list) {
            Vector<Object> row = new Vector<>();
            row.add(t.getTransactionId());
            row.add(t.getUserId());
            row.add(t.getTransactionDate());
            
            // Jika Courier ID 0, tampilkan "Unassigned"
            if (t.getCourierId() == 0) row.add("Unassigned");
            else row.add(t.getCourierId());
            
            row.add(t.getStatus());
            tableModel.addRow(row);
        }
    }

    private void loadCouriersToCombo() {
        TransactionController tc = TransactionController.getInstance();
        Vector<String> couriers = tc.getAllCouriers();
        
        if (couriers.isEmpty()) {
            actionCombo.addItem("No Couriers Found");
        } else {
            for (String c : couriers) {
                actionCombo.addItem(c);
            }
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new HomeView(currentUser);
            this.dispose();
        } 
        else if (e.getSource() == actionBtn) {
            handleAction();
        }
    }

    private void handleAction() {
        int selectedRow = transTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a transaction first!");
            return;
        }

        int transId = (int) tableModel.getValueAt(selectedRow, 0); // Ambil ID Transaksi dari tabel
        TransactionController tc = TransactionController.getInstance();

        if (currentUser.getUserRole().equals("Admin")) {
            // LOGIKA ADMIN: Assign Courier
            String selectedString = (String) actionCombo.getSelectedItem();
            
            if (selectedString == null || selectedString.equals("No Couriers Found")) {
                JOptionPane.showMessageDialog(this, "No courier available!");
                return;
            }
            
            // String formatnya "5 - Budi", kita butuh angka "5" saja
            // Split berdasarkan " - " lalu ambil elemen pertama
            try {
                int courierId = Integer.parseInt(selectedString.split(" - ")[0]);
                tc.assignCourier(transId, courierId);
                JOptionPane.showMessageDialog(this, "Courier Assigned Successfully!");
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error parsing courier ID");
            }
            
        } else if (currentUser.getUserRole().equals("Courier")) {
            // LOGIKA COURIER: Update Status
            String status = (String) actionCombo.getSelectedItem();
            tc.updateStatus(transId, status);
            JOptionPane.showMessageDialog(this, "Status Updated Successfully!");
        }

        loadData(); // Refresh tabel setelah update
    }
}