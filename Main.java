import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Enumeration;

public class Main extends JFrame {
    private static final Font POPPINS_REGULAR = loadFont("Poppins-Regular.ttf");
    private static final Font POPPINS_BOLD = loadFont("Poppins-Bold.ttf");

    // Layouts aur Panels
    private CardLayout cardLayout;
    private JPanel mainContainer;

    // Models & Data
    private DefaultTableModel inventoryModel;
    private DefaultTableModel cartModel;
    private double totalRevenue = 0.0;
    private int totalOrders = 0;
    private double currentBillTotal = 0.0;

    // Dashboard Labels
    private JLabel lblTotalRevenue;
    private JLabel lblTotalOrders;
    private JLabel lblTotalProducts;

    public Main() {
        installFonts();
        setTitle("MegaMart - Supermarket Management & Billing System");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        cardLayout = new CardLayout();
        mainContainer = new JPanel(cardLayout);

        // Screens banana
        mainContainer.add(createLoginScreen(), "LOGIN");
        mainContainer.add(createMainAppScreen(), "APP");

        add(mainContainer);
        cardLayout.show(mainContainer, "LOGIN"); // Pehle Login screen dikhao
    }

    // ================= 1. LOGIN SCREEN =================
    private JPanel createLoginScreen() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(24, 44, 97)); // Dark Blue Background

        JPanel loginBox = new JPanel(new GridLayout(5, 1, 10, 10));
        loginBox.setBackground(Color.WHITE);
        loginBox.setBorder(new EmptyBorder(30, 40, 30, 40));
        loginBox.setPreferredSize(new Dimension(400, 320));

        JLabel title = new JLabel("MEGAMART POS LOGIN", SwingConstants.CENTER);
        title.setFont(font(Font.BOLD, 20));
        title.setForeground(new Color(24, 44, 97));

        JTextField txtUser = new JTextField("admin");
        txtUser.setBorder(BorderFactory.createTitledBorder("Username"));

        JPasswordField txtPass = new JPasswordField("1234");
        txtPass.setBorder(BorderFactory.createTitledBorder("Password"));

        JButton btnLogin = new JButton("LOGIN TO SYSTEM");
        btnLogin.setBackground(new Color(39, 174, 96));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(font(Font.BOLD, 14));
        btnLogin.setFocusPainted(false);

        JLabel hint = new JLabel("Default ID: admin | Pass: 1234", SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);

        btnLogin.addActionListener(e -> {
            String u = txtUser.getText();
            String p = new String(txtPass.getPassword());
            if (u.equals("admin") && p.equals("1234")) {
                cardLayout.show(mainContainer, "APP");
            } else {
                JOptionPane.showMessageDialog(this, "Ghalat Username ya Password!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loginBox.add(title);
        loginBox.add(txtUser);
        loginBox.add(txtPass);
        loginBox.add(btnLogin);
        loginBox.add(hint);

        panel.add(loginBox);
        return panel;
    }

    // ================= 2. MAIN APPLICATION SCREEN =================
    private JPanel createMainAppScreen() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(24, 44, 97));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel appTitle = new JLabel("MegaMart - Enterprise ERP & Billing System");
        appTitle.setForeground(Color.WHITE);
        appTitle.setFont(font(Font.BOLD, 22));

        JButton btnLogout = new JButton("Logout");
        btnLogout.setBackground(new Color(231, 76, 60));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.addActionListener(e -> cardLayout.show(mainContainer, "LOGIN"));

        header.add(appTitle, BorderLayout.WEST);
        header.add(btnLogout, BorderLayout.EAST);

        // Tabs (Billing, Inventory, Analytics)
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(font(Font.BOLD, 14));

        // Pehle Inventory banayenge taake products load ho jayein
        JPanel inventoryPanel = createInventoryTab();
        JPanel billingPanel = createBillingTab();
        JPanel dashboardPanel = createDashboardTab();

        tabs.addTab("  Cash Counter (Billing)  ", billingPanel);
        tabs.addTab("  Inventory & Stock  ", inventoryPanel);
        tabs.addTab("  Sales Dashboard  ", dashboardPanel);

        panel.add(header, BorderLayout.NORTH);
        panel.add(tabs, BorderLayout.CENTER);

        return panel;
    }

    // ================= TAB 1: INVENTORY MANAGEMENT =================
    private JPanel createInventoryTab() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Table Model
        String[] cols = { "Product ID", "Product Name", "Category", "Price (Rs.)", "Stock Qty" };
        inventoryModel = new DefaultTableModel(cols, 0);

        // Dummy Data pehle se daal rahe hain
        inventoryModel.addRow(new Object[] { "P101", "Basmati Rice (5kg)", "Grocery", "1800.0", "50" });
        inventoryModel.addRow(new Object[] { "P102", "Cooking Oil (1L)", "Grocery", "520.0", "80" });
        inventoryModel.addRow(new Object[] { "P103", "Nestle Milk Pack", "Dairy", "280.0", "120" });
        inventoryModel.addRow(new Object[] { "P104", "Colgate Toothpaste", "Personal Care", "350.0", "40" });
        inventoryModel.addRow(new Object[] { "P105", "Lipton Tea (Large)", "Beverages", "950.0", "35" });

        JTable table = new JTable(inventoryModel);
        table.setRowHeight(28);
        table.getTableHeader().setFont(font(Font.BOLD, 14));

        // Left Form to Add Products
        JPanel form = new JPanel(new GridLayout(7, 1, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Add New Product"));
        form.setPreferredSize(new Dimension(300, 0));

        JTextField txtId = new JTextField();
        txtId.setBorder(BorderFactory.createTitledBorder("Product ID (e.g. P106)"));
        JTextField txtName = new JTextField();
        txtName.setBorder(BorderFactory.createTitledBorder("Product Name"));
        JTextField txtCat = new JTextField();
        txtCat.setBorder(BorderFactory.createTitledBorder("Category"));
        JTextField txtPrice = new JTextField();
        txtPrice.setBorder(BorderFactory.createTitledBorder("Price (Rs.)"));
        JTextField txtStock = new JTextField();
        txtStock.setBorder(BorderFactory.createTitledBorder("Stock Quantity"));

        JButton btnAdd = new JButton("Add Product to Stock");
        btnAdd.setBackground(new Color(41, 128, 185));
        btnAdd.setForeground(Color.WHITE);

        JButton btnDelete = new JButton("Delete Selected Product");
        btnDelete.setBackground(new Color(192, 57, 43));
        btnDelete.setForeground(Color.WHITE);

        btnAdd.addActionListener(e -> {
            if (txtId.getText().isEmpty() || txtName.getText().isEmpty() || txtPrice.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Tamam khane pur karein!");
                return;
            }
            inventoryModel.addRow(new Object[] { txtId.getText(), txtName.getText(), txtCat.getText(),
                    txtPrice.getText(), txtStock.getText() });
            txtId.setText("");
            txtName.setText("");
            txtCat.setText("");
            txtPrice.setText("");
            txtStock.setText("");
            updateDashboard();
            JOptionPane.showMessageDialog(this, "Product kamyabi se add ho gaya!");
        });

        btnDelete.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                inventoryModel.removeRow(row);
                updateDashboard();
            } else {
                JOptionPane.showMessageDialog(this, "Delete karne ke liye table se koi product select karein.");
            }
        });

        form.add(txtId);
        form.add(txtName);
        form.add(txtCat);
        form.add(txtPrice);
        form.add(txtStock);
        form.add(btnAdd);
        form.add(btnDelete);

        panel.add(form, BorderLayout.WEST);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        return panel;
    }

    // ================= TAB 2: BILLING / POS SYSTEM =================
    private JPanel createBillingTab() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 15, 15));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        // Left Side: Product Selection & Cart
        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));

        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Add Item to Bill"));

        JTextField txtSearchId = new JTextField("P101");
        txtSearchId.setBorder(BorderFactory.createTitledBorder("Enter Product ID (e.g. P101)"));

        JTextField txtQty = new JTextField("1");
        txtQty.setBorder(BorderFactory.createTitledBorder("Quantity"));

        JButton btnAddToCart = new JButton("Add to Cart >>");
        btnAddToCart.setBackground(new Color(39, 174, 96));
        btnAddToCart.setForeground(Color.WHITE);
        btnAddToCart.setFont(font(Font.BOLD, 14));

        JButton btnClearCart = new JButton("Clear Bill");
        btnClearCart.setBackground(new Color(243, 156, 18));
        btnClearCart.setForeground(Color.WHITE);

        inputPanel.add(txtSearchId);
        inputPanel.add(txtQty);
        inputPanel.add(btnClearCart);
        inputPanel.add(btnAddToCart);

        // Cart Table
        String[] cartCols = { "Item Name", "Price", "Qty", "Total" };
        cartModel = new DefaultTableModel(cartCols, 0);
        JTable cartTable = new JTable(cartModel);
        cartTable.setRowHeight(25);

        JLabel lblBillTotal = new JLabel("Total Amount: Rs. 0.0", SwingConstants.RIGHT);
        lblBillTotal.setFont(font(Font.BOLD, 20));
        lblBillTotal.setForeground(new Color(192, 57, 43));

        leftPanel.add(inputPanel, BorderLayout.NORTH);
        leftPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);
        leftPanel.add(lblBillTotal, BorderLayout.SOUTH);

        // Right Side: Receipt Area
        JPanel rightPanel = new JPanel(new BorderLayout(10, 10));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Customer Receipt"));

        JTextArea receiptArea = new JTextArea();
        receiptArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        receiptArea.setEditable(false);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        JButton btnGenerate = new JButton("Generate Final Receipt");
        btnGenerate.setBackground(new Color(24, 44, 97));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFont(font(Font.BOLD, 14));

        JButton btnPrint = new JButton("Print / Save PDF");
        btnPrint.setBackground(new Color(142, 68, 173));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(font(Font.BOLD, 14));

        btnPanel.add(btnGenerate);
        btnPanel.add(btnPrint);

        rightPanel.add(new JScrollPane(receiptArea), BorderLayout.CENTER);
        rightPanel.add(btnPanel, BorderLayout.SOUTH);

        // Button Actions
        btnAddToCart.addActionListener(e -> {
            String pid = txtSearchId.getText().trim();
            int qty;
            try {
                qty = Integer.parseInt(txtQty.getText().trim());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Quantity sahi number mein likhein!");
                return;
            }

            // Inventory mein dhoondo
            boolean found = false;
            for (int i = 0; i < inventoryModel.getRowCount(); i++) {
                if (inventoryModel.getValueAt(i, 0).toString().equalsIgnoreCase(pid)) {
                    String name = inventoryModel.getValueAt(i, 1).toString();
                    double price = Double.parseDouble(inventoryModel.getValueAt(i, 3).toString());
                    double itemTotal = price * qty;

                    cartModel.addRow(new Object[] { name, price, qty, itemTotal });
                    currentBillTotal += itemTotal;
                    lblBillTotal.setText("Total Amount: Rs. " + currentBillTotal);
                    found = true;
                    break;
                }
            }
            if (!found) {
                JOptionPane.showMessageDialog(this, "Product ID nahi mila! (Try: P101, P102, P103)");
            }
        });

        btnClearCart.addActionListener(e -> {
            cartModel.setRowCount(0);
            currentBillTotal = 0;
            lblBillTotal.setText("Total Amount: Rs. 0.0");
            receiptArea.setText("");
        });

        btnGenerate.addActionListener(e -> {
            if (cartModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "Pehle Cart mein kuch add karein!");
                return;
            }
            StringBuilder sb = new StringBuilder();
            sb.append("=========================================\n");
            sb.append("           MEGAMART SUPERMARKET          \n");
            sb.append("       Main Boulevard, Lahore/Karachi    \n");
            sb.append("=========================================\n");
            sb.append("Date: ").append(new SimpleDateFormat("dd-MM-yyyy HH:mm:ss").format(new Date())).append("\n");
            sb.append("-----------------------------------------\n");
            sb.append(String.format("%-18s %-7s %-5s %-8s\n", "Item", "Price", "Qty", "Total"));
            sb.append("-----------------------------------------\n");

            for (int i = 0; i < cartModel.getRowCount(); i++) {
                String name = cartModel.getValueAt(i, 0).toString();
                if (name.length() > 16)
                    name = name.substring(0, 16);
                String price = cartModel.getValueAt(i, 1).toString();
                String q = cartModel.getValueAt(i, 2).toString();
                String tot = cartModel.getValueAt(i, 3).toString();
                sb.append(String.format("%-18s %-7s %-5s %-8s\n", name, price, q, tot));
            }

            double tax = currentBillTotal * 0.05; // 5% GST
            double grandTotal = currentBillTotal + tax;

            sb.append("-----------------------------------------\n");
            sb.append(String.format("Sub-Total:                 Rs. %.2f\n", currentBillTotal));
            sb.append(String.format("GST Tax (5%%):              Rs. %.2f\n", tax));
            sb.append("=========================================\n");
            sb.append(String.format("GRAND TOTAL:               Rs. %.2f\n", grandTotal));
            sb.append("=========================================\n");
            sb.append("     Thank You for Shopping with Us!     \n");

            receiptArea.setText(sb.toString());

            // Update Analytics
            totalRevenue += grandTotal;
            totalOrders++;
            updateDashboard();
        });

        btnPrint.addActionListener(e -> {
            try {
                if (receiptArea.getText().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Pehle Receipt Generate karein!");
                    return;
                }
                receiptArea.print(); // Opens Windows/Mac Print or Save to PDF dialog
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        panel.add(leftPanel);
        panel.add(rightPanel);
        return panel;
    }

    // ================= TAB 3: SALES DASHBOARD =================
    private JPanel createDashboardTab() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 20));
        panel.setBorder(new EmptyBorder(50, 30, 300, 30));

        lblTotalRevenue = createStatCard("Total Sales Revenue", "Rs. 0.0", new Color(39, 174, 96));
        lblTotalOrders = createStatCard("Total Bills Generated", "0", new Color(41, 128, 185));
        lblTotalProducts = createStatCard("Products in Inventory", String.valueOf(inventoryModel.getRowCount()),
                new Color(142, 68, 173));

        panel.add(lblTotalRevenue);
        panel.add(lblTotalOrders);
        panel.add(lblTotalProducts);

        return panel;
    }

    private JLabel createStatCard(String title, String value, Color bg) {
        JLabel label = new JLabel("<html><center><span style='font-size:14px;'>" + title
                + "</span><br><br><span style='font-size:26px; font-weight:bold;'>" + value + "</span></center></html>",
                SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(bg);
        label.setForeground(Color.WHITE);
        label.setBorder(BorderFactory.createLineBorder(Color.WHITE, 3));
        return label;
    }

    private void updateDashboard() {
        if (lblTotalRevenue != null) {
            lblTotalRevenue.setText(
                    "<html><center><span style='font-size:14px;'>Total Sales Revenue</span><br><br><span style='font-size:26px; font-weight:bold;'>Rs. "
                            + String.format("%.2f", totalRevenue) + "</span></center></html>");
            lblTotalOrders.setText(
                    "<html><center><span style='font-size:14px;'>Total Bills Generated</span><br><br><span style='font-size:26px; font-weight:bold;'>"
                            + totalOrders + "</span></center></html>");
            lblTotalProducts.setText(
                    "<html><center><span style='font-size:14px;'>Products in Inventory</span><br><br><span style='font-size:26px; font-weight:bold;'>"
                            + inventoryModel.getRowCount() + "</span></center></html>");
        }
    }

    private static Font font(int style, int size) {
        Font face = (style & Font.BOLD) != 0 ? POPPINS_BOLD : POPPINS_REGULAR;
        return face.deriveFont(style, (float) size);
    }

    private static Font loadFont(String fileName) {
        Path path = Paths.get("src", "fonts", fileName);
        try (InputStream stream = Files.newInputStream(path)) {
            Font loaded = Font.createFont(Font.TRUETYPE_FONT, stream);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
            return loaded;
        } catch (IOException | FontFormatException e) {
            throw new IllegalStateException("Unable to load Poppins font: " + path, e);
        }
    }

    private static void installFonts() {
        UIDefaults defaults = UIManager.getDefaults();
        Enumeration<Object> keys = defaults.keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = defaults.get(key);
            if (value instanceof Font) {
                Font current = (Font) value;
                defaults.put(key, font(current.getStyle(), current.getSize()));
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Main().setVisible(true);
        });
    }
}