package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

import controllers.UserController;
import models.User;

public class LoginView extends JFrame implements ActionListener {

    // Komponen UI
    private JLabel titleLbl, emailLbl, passLbl;
    private JTextField emailTxt;
    private JPasswordField passTxt;
    private JButton loginBtn, registerBtn;
    private JPanel mainPanel, formPanel, buttonPanel;

    public LoginView() {
        init();
    }

    private void init() {
        // Setup Frame Dasar
        setTitle("JoymarKet - Login");
        setSize(400, 300);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Agar muncul di tengah layar
        setLayout(new BorderLayout());

        // 1. Title Panel
        titleLbl = new JLabel("JoymarKet Login", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 24));
        add(titleLbl, BorderLayout.NORTH);

        // 2. Form Panel (Grid Layout untuk label & text field)
        formPanel = new JPanel(new GridLayout(2, 2, 10, 10)); // 2 baris, 2 kolom
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        emailLbl = new JLabel("Email:");
        emailTxt = new JTextField();
        
        passLbl = new JLabel("Password:");
        passTxt = new JPasswordField();

        formPanel.add(emailLbl);
        formPanel.add(emailTxt);
        formPanel.add(passLbl);
        formPanel.add(passTxt);

        add(formPanel, BorderLayout.CENTER);

        // 3. Button Panel
        buttonPanel = new JPanel(new FlowLayout());
        
        loginBtn = new JButton("Login");
        registerBtn = new JButton("Register Here");

        // Pasang Action Listener (Event Handling)
        loginBtn.addActionListener(this);
        registerBtn.addActionListener(this);

        buttonPanel.add(loginBtn);
        buttonPanel.add(registerBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == loginBtn) {
            handleLogin();
        } else if (e.getSource() == registerBtn) {
            // Pindah ke halaman Register
            new RegisterView();
            this.dispose(); // Tutup window login
        }
    }

    private void handleLogin() {
        String email = emailTxt.getText();
        String password = new String(passTxt.getPassword());

        // PANGGIL CONTROLLER (Validasi & Cek DB)
        UserController uc = UserController.getInstance();
        User user = uc.login(email, password);

        if (user != null) {
            JOptionPane.showMessageDialog(this, "Welcome, " + user.getUserName() + "!");
            new HomeView(user); // Buka HomeView dengan membawa data user
            this.dispose();     // Tutup LoginView
        } else {
            JOptionPane.showMessageDialog(this, "Invalid Email or Password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
        }
    }
}