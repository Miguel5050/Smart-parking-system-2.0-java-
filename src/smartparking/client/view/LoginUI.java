package smartparking.client.view;

import smartparking.client.controller.LoginController;
import smartparking.common.User;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginUI extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private LoginController controller;

    public LoginUI() {
        controller = new LoginController();

        setTitle("Smart Parking System - Login (Client)");
        setSize(300, 200);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        passwordField = new JPasswordField();
        panel.add(passwordField);

        loginButton = new JButton("Login");
        panel.add(new JLabel("")); // Dummy placeholder
        panel.add(loginButton);

        add(panel);

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                authenticateUser();
            }
        });
    }

    private void authenticateUser() {
        String user = usernameField.getText();
        String pass = new String(passwordField.getPassword());

        try {
            User authenticatedUser = controller.authenticate(user, pass);
            JOptionPane.showMessageDialog(this, "Login Successful!");
            this.dispose();

            if ("Admin".equalsIgnoreCase(authenticatedUser.getRole())) {
                new AdminUI().setVisible(true);
            } else {
                new CustomerUI(authenticatedUser.getId()).setVisible(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
