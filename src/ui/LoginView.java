package ui;

import utils.Theme;
import utils.VectorIcon;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginView extends JFrame {

    public LoginView() {
        setTitle("MegaMart Enterprise POS - Authentication");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel main = new JPanel(new GridLayout(1, 2));

        // Left Branding Panel
        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(Theme.SIDEBAR_BG);
        JPanel brandBox = new JPanel(new GridLayout(4, 1, 8, 8));
        brandBox.setOpaque(false);

        JLabel iconLbl = new JLabel(new VectorIcon(VectorIcon.Type.POS, 56, Theme.PRIMARY));
        JLabel title = new JLabel("MEGAMART ERP", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JLabel sub = new JLabel("Enterprise Point of Sale & Inventory", SwingConstants.CENTER);
        sub.setFont(Theme.FONT_REGULAR);
        sub.setForeground(new Color(148, 163, 184));

        JLabel ver = new JLabel("v3.5 Professional Edition", SwingConstants.CENTER);
        ver.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        ver.setForeground(Theme.SUCCESS);

        brandBox.add(iconLbl);
        brandBox.add(title);
        brandBox.add(sub);
        brandBox.add(ver);
        brandPanel.add(brandBox);

        // Right Login Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);

        JPanel formBox = new JPanel(new GridLayout(6, 1, 12, 12));
        formBox.setBackground(Color.WHITE);
        formBox.setPreferredSize(new Dimension(320, 340));

        JLabel loginHeading = new JLabel("Operator Sign In");
        loginHeading.setFont(Theme.FONT_TITLE);
        loginHeading.setForeground(Theme.TEXT_DARK);

        JTextField txtUser = Theme.createInput("Operator Username");
        txtUser.setText("admin");

        JPasswordField txtPass = new JPasswordField("1234");
        txtPass.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)),
                        "Security PIN / Password"),
                new EmptyBorder(4, 8, 4, 8)));

        JButton btnLogin = Theme.createButton("AUTHENTICATE & LAUNCH [ENTER]", Theme.PRIMARY, VectorIcon.Type.USER);

        JLabel credHint = new JLabel("Default Operator: admin  |  PIN: 1234", SwingConstants.CENTER);
        credHint.setFont(Theme.FONT_REGULAR);
        credHint.setForeground(Theme.TEXT_MUTED);

        Action loginAction = new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (txtUser.getText().trim().equals("admin") && new String(txtPass.getPassword()).equals("1234")) {
                    dispose();
                    new MainPOSView("Admin (Counter #01)").setVisible(true);
                } else {
                    JOptionPane.showMessageDialog(LoginView.this, "Invalid Operator ID or PIN!", "Access Denied",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        btnLogin.addActionListener(loginAction);
        getRootPane().setDefaultButton(btnLogin);

        formBox.add(loginHeading);
        formBox.add(txtUser);
        formBox.add(txtPass);
        formBox.add(btnLogin);
        formBox.add(credHint);

        formPanel.add(formBox);

        main.add(brandPanel);
        main.add(formPanel);
        add(main);
    }
}