package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

import controllers.UserController;

public class RegisterView extends JFrame implements ActionListener {

    private JLabel titleLbl, nameLbl, emailLbl, passLbl, confPassLbl, phoneLbl, addressLbl, genderLbl;
    private JTextField nameTxt, emailTxt, phoneTxt;
    private JPasswordField passTxt, confPassTxt;
    private JTextArea addressTxt;
    private JRadioButton maleRb, femaleRb;
    private ButtonGroup genderGroup;
    private JButton registerBtn, backBtn;
    private JPanel formPanel, buttonPanel, genderPanel;

    public RegisterView() {
        init();
    }

    private void init() {
        setTitle("JoymarKet - Register");
        setSize(500, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Title
        titleLbl = new JLabel("Create New Account", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLbl, BorderLayout.NORTH);

        // Form Panel (GridLayout)
        formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Inisialisasi Komponen
        nameLbl = new JLabel("Full Name:");
        nameTxt = new JTextField();

        emailLbl = new JLabel("Email:");
        emailTxt = new JTextField();

        passLbl = new JLabel("Password:");
        passTxt = new JPasswordField();

        confPassLbl = new JLabel("Confirm Password:");
        confPassTxt = new JPasswordField();

        phoneLbl = new JLabel("Phone Number:");
        phoneTxt = new JTextField();

        addressLbl = new JLabel("Address:");
        addressTxt = new JTextArea();
        addressTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        genderLbl = new JLabel("Gender:");
        genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        maleRb = new JRadioButton("Male");
        femaleRb = new JRadioButton("Female");
        genderGroup = new ButtonGroup();
        genderGroup.add(maleRb);
        genderGroup.add(femaleRb);
        genderPanel.add(maleRb);
        genderPanel.add(femaleRb);

        // Add components to Form Panel
        formPanel.add(nameLbl); formPanel.add(nameTxt);
        formPanel.add(emailLbl); formPanel.add(emailTxt);
        formPanel.add(passLbl); formPanel.add(passTxt);
        formPanel.add(confPassLbl); formPanel.add(confPassTxt);
        formPanel.add(phoneLbl); formPanel.add(phoneTxt);
        formPanel.add(addressLbl); formPanel.add(addressTxt);
        formPanel.add(genderLbl); formPanel.add(genderPanel);

        add(formPanel, BorderLayout.CENTER);

        // Button Panel
        buttonPanel = new JPanel(new FlowLayout());
        registerBtn = new JButton("Register");
        backBtn = new JButton("Back to Login");

        registerBtn.addActionListener(this);
        backBtn.addActionListener(this);

        buttonPanel.add(registerBtn);
        buttonPanel.add(backBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new LoginView();
            this.dispose();
        } else if (e.getSource() == registerBtn) {
            handleRegister();
        }
    }

    private void handleRegister() {
        String name = nameTxt.getText();
        String email = emailTxt.getText();
        String pass = new String(passTxt.getPassword());
        String confPass = new String(confPassTxt.getPassword());
        String phone = phoneTxt.getText();
        String address = addressTxt.getText();
        String gender = maleRb.isSelected() ? "Male" : (femaleRb.isSelected() ? "Female" : "");

        // PANGGIL CONTROLLER
        UserController uc = UserController.getInstance();
        String result = uc.register(name, email, pass, confPass, phone, address, gender);

        if (result.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Registration Successful!");
            new LoginView();
            this.dispose();
        } else {
            // Tampilkan pesan error spesifik dari Controller (misal: "Email must end with @gmail.com")
            JOptionPane.showMessageDialog(this, result, "Validation Error", JOptionPane.WARNING_MESSAGE);
        }
    }
}