package views;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

import controllers.UserController;
import models.User;

public class EditProfileView extends JFrame implements ActionListener {

    private User currentUser;
    
    private JLabel titleLbl, nameLbl, phoneLbl, addressLbl;
    private JTextField nameTxt, phoneTxt;
    private JTextArea addressTxt;
    private JButton saveBtn, backBtn;
    private JPanel formPanel, buttonPanel;

    public EditProfileView(User user) {
        this.currentUser = user;
        init();
    }

    private void init() {
        setTitle("JoymarKet - Edit Profile");
        setSize(500, 400);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Title
        titleLbl = new JLabel("Edit Profile", SwingConstants.CENTER);
        titleLbl.setFont(new Font("Arial", Font.BOLD, 20));
        add(titleLbl, BorderLayout.NORTH);

        // Form
        formPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        nameLbl = new JLabel("Full Name:");
        nameTxt = new JTextField(currentUser.getUserName());

        phoneLbl = new JLabel("Phone Number:");
        phoneTxt = new JTextField(currentUser.getUserPhone());

        addressLbl = new JLabel("Address:");
        addressTxt = new JTextArea(currentUser.getUserAddress());
        addressTxt.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        formPanel.add(nameLbl); formPanel.add(nameTxt);
        formPanel.add(phoneLbl); formPanel.add(phoneTxt);
        formPanel.add(addressLbl); formPanel.add(addressTxt);

        add(formPanel, BorderLayout.CENTER);

        // Buttons
        buttonPanel = new JPanel(new FlowLayout());
        saveBtn = new JButton("Save Changes");
        backBtn = new JButton("Back");

        saveBtn.addActionListener(this);
        backBtn.addActionListener(this);

        buttonPanel.add(saveBtn);
        buttonPanel.add(backBtn);

        add(buttonPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new HomeView(currentUser);
            this.dispose();
        } 
        else if (e.getSource() == saveBtn) {
            handleUpdate();
        }
    }

    private void handleUpdate() {
        String newName = nameTxt.getText();
        String newPhone = phoneTxt.getText();
        String newAddress = addressTxt.getText();

        UserController uc = UserController.getInstance();
        String res = uc.updateProfile(currentUser.getUserId(), newName, newPhone, newAddress);

        if (res.equals("Success")) {
            JOptionPane.showMessageDialog(this, "Profile Updated Successfully!");
            
            // Update data di object User local biar sinkron
            currentUser.setUserName(newName);
            currentUser.setUserPhone(newPhone);
            currentUser.setUserAddress(newAddress);
            
            new HomeView(currentUser);
            this.dispose();
        } else {
            JOptionPane.showMessageDialog(this, res, "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}