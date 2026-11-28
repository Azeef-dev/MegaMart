package ui;

import models.CartItem;
import models.Product;
import services.DataStore;
import utils.Theme;
import utils.VectorIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MainPOSView extends JFrame {

    private final String cashierName;
    private CardLayout contentLayout;
    private JPanel contentPanel;

    private JButton navPOS, navInv, navDash;

    private DefaultTableModel cartTableModel;
    private DefaultTableModel invTableModel;
    private DefaultTableModel quickLookupModel;
    private List<CartItem> cartItems = new ArrayList<>();

    private JTextField txtProdId, txtQty, txtCustName, txtDiscount, txtCashReceived;
    private JLabel lblSubTotal, lblTax, lblGrandTotal;
    private JEditorPane receiptPane;
    private JTable cartTable;

    private JLabel kpiRevenue, kpiOrders, kpiProducts, kpiLowStock;

    public MainPOSView(String cashierName) {
        this.cashierName = cashierName;
        setTitle("MegaMart Enterprise ERP & Point of Sale System");
        setSize(1320, 780);
        setMinimumSize(new Dimension(1150, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(createTopBar(), BorderLayout.NORTH);
        add(createSidebar(), BorderLayout.WEST);

        contentLayout = new CardLayout();
        contentPanel = new JPanel(contentLayout);
        contentPanel.setBackground(Theme.MAIN_BG);

        JPanel invView = createInventoryView();
        JPanel posView = createPOSView();
        JPanel dashView = createDashboardView();

        contentPanel.add(posView, "POS");
        contentPanel.add(invView, "INV");
        contentPanel.add(dashView, "DASH");

        add(contentPanel, BorderLayout.CENTER);
        add(createShortcutStatusBar(), BorderLayout.SOUTH);

        setupGlobalShortcuts();
        switchTab("POS");
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
                new EmptyBorder(10, 20, 10, 20)));

        JLabel title = new JLabel("MEGAMART ENTERPRISE POS");
        title.setIcon(new VectorIcon(VectorIcon.Type.POS, 22, Theme.PRIMARY));
        title.setIconTextGap(10);
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.TEXT_DARK);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightBox.setOpaque(false);

        JLabel operator = new JLabel("Terminal Operator: " + cashierName);
        operator.setIcon(new VectorIcon(VectorIcon.Type.USER, 18, Theme.SUCCESS));
        operator.setFont(Theme.FONT_BOLD);
        operator.setForeground(Theme.TEXT_MUTED);

        JButton btnLogout = Theme.createButton("Logout [F12]", Theme.DANGER, VectorIcon.Type.LOGOUT);
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });

        rightBox.add(operator);
        rightBox.add(btnLogout);

        bar.add(title, BorderLayout.WEST);
        bar.add(rightBox, BorderLayout.EAST);
        return bar;
    }

    private JPanel createSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(Theme.SIDEBAR_BG);
        side.setPreferredSize(new Dimension(230, 0));
        side.setBorder(new EmptyBorder(20, 12, 20, 12));

        JPanel menu = new JPanel(new GridLayout(6, 1, 0, 10));
        menu.setOpaque(false);

        JLabel menuLbl = new JLabel("MAIN NAVIGATION");
        menuLbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
        menuLbl.setForeground(new Color(100, 116, 139));
        menuLbl.setBorder(new EmptyBorder(0, 10, 0, 0));

        navPOS = createNavButton("Cash Counter [F1]", VectorIcon.Type.POS);
        navInv = createNavButton("Inventory Stock [F2]", VectorIcon.Type.INVENTORY);
        navDash = createNavButton("Sales Analytics [F3]", VectorIcon.Type.ANALYTICS);

        navPOS.addActionListener(e -> switchTab("POS"));
        navInv.addActionListener(e -> switchTab("INV"));
        navDash.addActionListener(e -> switchTab("DASH"));

        menu.add(menuLbl);
        menu.add(navPOS);
        menu.add(navInv);
        menu.add(navDash);

        side.add(menu, BorderLayout.NORTH);
        return side;
    }

    private JButton createNavButton(String text, VectorIcon.Type icon) {
        JButton btn = new JButton(text, new VectorIcon(icon, 20, Color.WHITE));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setFont(Theme.FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(Theme.SIDEBAR_BG);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(12, 14, 12, 14));
        return btn;
    }

    private void switchTab(String tab) {
        contentLayout.show(contentPanel, tab);
        navPOS.setBackground(tab.equals("POS") ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
        navInv.setBackground(tab.equals("INV") ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
        navDash.setBackground(tab.equals("DASH") ? Theme.SIDEBAR_ACTIVE : Theme.SIDEBAR_BG);
        if (tab.equals("DASH"))
            refreshDashboard();
    }

    private JPanel createPOSView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Theme.MAIN_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel leftArea = new JPanel(new BorderLayout(12, 12));
        leftArea.setOpaque(false);

        JPanel inputCard = new JPanel(new GridLayout(2, 4, 10, 10));
        inputCard.setBackground(Color.WHITE);
        inputCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 12, 12, 12)));

        txtProdId = Theme.createInput("Scan / Enter Product ID");
        txtProdId.setText("P101");
        txtQty = Theme.createInput("Quantity");
        txtQty.setText("1");
        txtCustName = Theme.createInput("Customer Name");
        txtCustName.setText("Walk-in Customer");
        txtDiscount = Theme.createInput("Discount (%)");
        txtDiscount.setText("0");
        txtCashReceived = Theme.createInput("Cash Tendered (Rs.)");
        txtCashReceived.setText("5000");

        JButton btnAddItem = Theme.createButton("Add Item [Enter]", Theme.SUCCESS, VectorIcon.Type.ADD);
        JButton btnRemoveItem = Theme.createButton("Remove [Del]", Theme.DANGER, VectorIcon.Type.DELETE);
        JButton btnClearBill = Theme.createButton("Clear [Esc]", Theme.WARNING, VectorIcon.Type.CLEAR);

        inputCard.add(txtProdId);
        inputCard.add(txtQty);
        inputCard.add(txtCustName);
        inputCard.add(btnAddItem);
        inputCard.add(txtDiscount);
        inputCard.add(txtCashReceived);
        inputCard.add(btnRemoveItem);
        inputCard.add(btnClearBill);

        JSplitPane tablesSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        tablesSplit.setResizeWeight(0.62);
        tablesSplit.setBorder(null);

        cartTableModel = new DefaultTableModel(
                new String[] { "Code", "Item Description", "Unit Price", "Qty", "Line Total" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        cartTable = new JTable(cartTableModel);
        Theme.styleTable(cartTable);
        JPanel cartBox = new JPanel(new BorderLayout());
        cartBox.setBackground(Color.WHITE);
        cartBox.setBorder(BorderFactory.createTitledBorder("Current Customer Cart"));
        cartBox.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        quickLookupModel = new DefaultTableModel(
                new String[] { "Code", "Product Name", "Category", "Price (Rs.)", "Available Stock" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable lookupTable = new JTable(quickLookupModel);
        Theme.styleTable(lookupTable);
        refreshLookupTable();

        lookupTable.getSelectionModel().addListSelectionListener(e -> {
            int r = lookupTable.getSelectedRow();
            if (r >= 0) {
                txtProdId.setText(quickLookupModel.getValueAt(r, 0).toString());
            }
        });

        JPanel lookupBox = new JPanel(new BorderLayout());
        lookupBox.setBackground(Color.WHITE);
        lookupBox
                .setBorder(BorderFactory.createTitledBorder("Quick Catalog Lookup (Click any item to auto-fill Code)"));
        lookupBox.add(new JScrollPane(lookupTable), BorderLayout.CENTER);

        tablesSplit.setTopComponent(cartBox);
        tablesSplit.setBottomComponent(lookupBox);

        JPanel summaryBar = new JPanel(new GridLayout(1, 3, 15, 0));
        summaryBar.setBackground(Theme.SIDEBAR_BG);
        summaryBar.setBorder(new EmptyBorder(12, 18, 12, 18));

        lblSubTotal = new JLabel("Sub-Total: Rs. 0.00");
        lblSubTotal.setForeground(Color.WHITE);
        lblSubTotal.setFont(Theme.FONT_SUBTITLE);

        lblTax = new JLabel("GST (5%): Rs. 0.00");
        lblTax.setForeground(new Color(148, 163, 184));
        lblTax.setFont(Theme.FONT_SUBTITLE);

        lblGrandTotal = new JLabel("NET PAYABLE: Rs. 0.00", SwingConstants.RIGHT);
        lblGrandTotal.setForeground(Theme.SUCCESS);
        lblGrandTotal.setFont(new Font("Segoe UI", Font.BOLD, 18));

        summaryBar.add(lblSubTotal);
        summaryBar.add(lblTax);
        summaryBar.add(lblGrandTotal);

        leftArea.add(inputCard, BorderLayout.NORTH);
        leftArea.add(tablesSplit, BorderLayout.CENTER);
        leftArea.add(summaryBar, BorderLayout.SOUTH);

        JPanel receiptCard = new JPanel(new BorderLayout(10, 10));
        receiptCard.setBackground(Color.WHITE);
        receiptCard.setPreferredSize(new Dimension(410, 0));
        receiptCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(12, 12, 12, 12)));

        JLabel recHeader = new JLabel("THERMAL RECEIPT PREVIEW");
        recHeader.setIcon(new VectorIcon(VectorIcon.Type.RECEIPT, 18, Theme.PRIMARY));
        recHeader.setFont(Theme.FONT_SUBTITLE);

        receiptPane = new JEditorPane();
        receiptPane.setContentType("text/html");
        receiptPane.setEditable(false);
        receiptPane.setBackground(new Color(250, 250, 250));
        showEmptyReceipt();

        JPanel recButtons = new JPanel(new GridLayout(1, 2, 10, 0));
        recButtons.setOpaque(false);
        JButton btnCheckout = Theme.createButton("Generate Bill [F5]", Theme.PRIMARY, VectorIcon.Type.RECEIPT);
        JButton btnPrint = Theme.createButton("Print / PDF [Ctrl+P]", Theme.PURPLE, VectorIcon.Type.PRINT);

        recButtons.add(btnCheckout);
        recButtons.add(btnPrint);

        receiptCard.add(recHeader, BorderLayout.NORTH);
        receiptCard.add(new JScrollPane(receiptPane), BorderLayout.CENTER);
        receiptCard.add(recButtons, BorderLayout.SOUTH);

        btnAddItem.addActionListener(e -> addItemToCart());
        txtProdId.addActionListener(e -> addItemToCart());
        txtQty.addActionListener(e -> addItemToCart());
        btnRemoveItem.addActionListener(e -> removeSelectedCartItem());
        btnClearBill.addActionListener(e -> clearCart());
        btnCheckout.addActionListener(e -> generateProfessionalReceipt());
        btnPrint.addActionListener(e -> printReceipt());

        panel.add(leftArea, BorderLayout.CENTER);
        panel.add(receiptCard, BorderLayout.EAST);
        return panel;
    }

    private JPanel createInventoryView() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(Theme.MAIN_BG);
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));

        invTableModel = new DefaultTableModel(
                new String[] { "Product Code", "Product Name", "Category", "Unit Price (Rs.)", "In-Stock Qty" }, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable invTable = new JTable(invTableModel);
        Theme.styleTable(invTable);
        refreshInventoryTable();

        JPanel formCard = new JPanel(new GridLayout(8, 1, 10, 10));
        formCard.setBackground(Color.WHITE);
        formCard.setPreferredSize(new Dimension(320, 0));
        formCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240)),
                new EmptyBorder(15, 15, 15, 15)));

        JLabel fTitle = new JLabel("Register New Inventory");
        fTitle.setIcon(new VectorIcon(VectorIcon.Type.INVENTORY, 20, Theme.PRIMARY));
        fTitle.setFont(Theme.FONT_SUBTITLE);

        JTextField fCode = Theme.createInput("Product Code (e.g. P109)");
        JTextField fName = Theme.createInput("Product Title");
        JTextField fCat = Theme.createInput("Department / Category");
        JTextField fPrice = Theme.createInput("Retail Price (Rs.)");
        JTextField fStock = Theme.createInput("Initial Stock Units");

        JButton btnSaveProd = Theme.createButton("Save to Inventory", Theme.SUCCESS, VectorIcon.Type.ADD);
        JButton btnDelProd = Theme.createButton("Delete Selected Row", Theme.DANGER, VectorIcon.Type.DELETE);

        btnSaveProd.addActionListener(e -> {
            try {
                String code = fCode.getText().trim().toUpperCase();
                String name = fName.getText().trim();
                String cat = fCat.getText().trim();
                double price = Double.parseDouble(fPrice.getText().trim());
                int stock = Integer.parseInt(fStock.getText().trim());
                if (code.isEmpty() || name.isEmpty())
                    throw new Exception();

                DataStore.products.add(new Product(code, name, cat, price, stock));
                refreshInventoryTable();
                refreshLookupTable();
                fCode.setText("");
                fName.setText("");
                fCat.setText("");
                fPrice.setText("");
                fStock.setText("");
                JOptionPane.showMessageDialog(this, "Product added to master catalog!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Please enter valid product details and numeric price/stock.",
                        "Validation Error", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnDelProd.addActionListener(e -> {
            int row = invTable.getSelectedRow();
            if (row >= 0) {
                DataStore.products.remove(row);
                refreshInventoryTable();
                refreshLookupTable();
            } else {
                JOptionPane.showMessageDialog(this, "Select a product row from the table first.");
            }
        });

        formCard.add(fTitle);
        formCard.add(fCode);
        formCard.add(fName);
        formCard.add(fCat);
        formCard.add(fPrice);
        formCard.add(fStock);
        formCard.add(btnSaveProd);
        formCard.add(btnDelProd);

        panel.add(formCard, BorderLayout.WEST);
        panel.add(new JScrollPane(invTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDashboardView() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(Theme.MAIN_BG);
        panel.setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);

        kpiRevenue = createKPICard("TOTAL GROSS REVENUE", "Rs. 0.00", Theme.SUCCESS);
        kpiOrders = createKPICard("COMPLETED INVOICES", "0", Theme.PRIMARY);
        kpiProducts = createKPICard("ACTIVE SKU PRODUCTS", String.valueOf(DataStore.products.size()), Theme.PURPLE);
        kpiLowStock = createKPICard("SYSTEM STATUS", "ONLINE & SYNCED", Theme.SIDEBAR_BG);

        grid.add(kpiRevenue);
        grid.add(kpiOrders);
        grid.add(kpiProducts);
        grid.add(kpiLowStock);

        panel.add(grid, BorderLayout.NORTH);
        return panel;
    }

    private JLabel createKPICard(String title, String val, Color accent) {
        JLabel card = new JLabel(
                "<html><div style='padding:15px;'><span style='font-size:11px; color:#64748b;'>" + title +
                        "</span><br><br><span style='font-size:24px; font-weight:bold; color:#0f172a;'>" + val
                        + "</span></div></html>");
        card.setOpaque(true);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createMatteBorder(0, 6, 0, 0, accent));
        card.setPreferredSize(new Dimension(0, 140));
        return card;
    }

    private JPanel createShortcutStatusBar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        bar.setBackground(new Color(30, 41, 59));

        String[] keys = {
                "[F1] Cash Counter", "[F2] Inventory", "[F3] Analytics",
                "[Enter] Add Item", "[F5] Generate Receipt", "[Ctrl+P] Print PDF",
                "[Del] Remove Item", "[Esc] Clear Bill"
        };
        for (String k : keys) {
            JLabel lbl = new JLabel(k);
            lbl.setFont(new Font("Consolas", Font.BOLD, 12));
            lbl.setForeground(new Color(226, 232, 240));
            bar.add(lbl);
        }
        return bar;
    }

    private void addItemToCart() {
        String code = txtProdId.getText().trim();
        Product p = DataStore.findById(code);
        if (p == null) {
            JOptionPane.showMessageDialog(this, "Product ID [" + code + "] not found in Inventory!", "Item Not Found",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        int qty;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
            if (qty <= 0)
                throw new Exception();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid positive quantity.");
            return;
        }

        for (CartItem item : cartItems) {
            if (item.getProduct().getId().equalsIgnoreCase(p.getId())) {
                item.setQuantity(item.getQuantity() + qty);
                refreshCartUI();
                return;
            }
        }
        cartItems.add(new CartItem(p, qty));
        refreshCartUI();
    }

    private void removeSelectedCartItem() {
        int r = cartTable.getSelectedRow();
        if (r >= 0 && r < cartItems.size()) {
            cartItems.remove(r);
            refreshCartUI();
        }
    }

    private void clearCart() {
        cartItems.clear();
        refreshCartUI();
        showEmptyReceipt();
    }

    private void refreshCartUI() {
        cartTableModel.setRowCount(0);
        double sub = 0;
        for (CartItem item : cartItems) {
            sub += item.getTotal();
            cartTableModel.addRow(new Object[] {
                    item.getProduct().getId(),
                    item.getProduct().getName(),
                    String.format("%.2f", item.getProduct().getPrice()),
                    item.getQuantity(),
                    String.format("%.2f", item.getTotal())
            });
        }
        double discPct = 0;
        try {
            discPct = Double.parseDouble(txtDiscount.getText().trim());
        } catch (Exception ignored) {
        }
        double discAmt = sub * (discPct / 100.0);
        double taxable = sub - discAmt;
        double gst = taxable * 0.05;
        double net = taxable + gst;

        lblSubTotal.setText(String.format("Sub-Total: Rs. %.2f", sub));
        lblTax.setText(String.format("GST (5%%): Rs. %.2f", gst));
        lblGrandTotal.setText(String.format("NET PAYABLE: Rs. %.2f", net));
    }

    private void showEmptyReceipt() {
        receiptPane.setText(
                "<html><body style='font-family:Consolas, monospace; color:#64748b; text-align:center; padding-top:120px;'>"
                        +
                        "<h3>NO ACTIVE INVOICE</h3><p>Scan items and press <b>[F5]</b> to generate a thermal receipt.</p></body></html>");
    }

    private void generateProfessionalReceipt() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty! Add products before generating receipt.");
            return;
        }

        double sub = 0;
        for (CartItem item : cartItems)
            sub += item.getTotal();

        double discPct = 0;
        try {
            discPct = Double.parseDouble(txtDiscount.getText().trim());
        } catch (Exception ignored) {
        }
        double discAmt = sub * (discPct / 100.0);
        double gst = (sub - discAmt) * 0.05;
        double grandTotal = (sub - discAmt) + gst;

        double cash = grandTotal;
        try {
            cash = Double.parseDouble(txtCashReceived.getText().trim());
        } catch (Exception ignored) {
        }
        double change = cash - grandTotal;

        int invNo = ++DataStore.invoiceCounter;
        String dateStr = new SimpleDateFormat("dd-MMM-yyyy hh:mm:ss a").format(new Date());

        StringBuilder rowsHtml = new StringBuilder();
        for (CartItem item : cartItems) {
            rowsHtml.append("<tr>")
                    .append("<td style='padding:3px 0;'>").append(item.getProduct().getName()).append("</td>")
                    .append("<td align='center'>").append(item.getQuantity()).append("</td>")
                    .append("<td align='right'>").append(String.format("%.0f", item.getProduct().getPrice()))
                    .append("</td>")
                    .append("<td align='right'><b>").append(String.format("%.2f", item.getTotal())).append("</b></td>")
                    .append("</tr>");
        }

        String html = "<html><body style='font-family:Consolas, monospace; font-size:11px; color:#111; margin:10px;'>" +
                "<div style='text-align:center;'>" +
                "<h2 style='margin:0; font-size:16px;'>MEGAMART SUPERMARKET</h2>" +
                "<p style='margin:2px 0;'>Plot #42, Commercial Zone, Main Boulevard<br>NTN: 8849201-7 | STRN: 32-77-8819-001</p>"
                +
                "<hr style='border:1px dashed #000;'>" +
                "</div>" +
                "<table width='100%' style='font-size:10px;'>" +
                "<tr><td><b>INVOICE #:</b> INV-" + invNo + "</td><td align='right'><b>DATE:</b> " + dateStr
                + "</td></tr>" +
                "<tr><td><b>CUSTOMER:</b> " + txtCustName.getText() + "</td><td align='right'><b>OPERATOR:</b> "
                + cashierName + "</td></tr>" +
                "</table>" +
                "<hr style='border:1px dashed #000;'>" +
                "<table width='100%' style='font-size:10px; border-collapse:collapse;'>" +
                "<tr style='border-bottom:1px solid #000;'><th align='left'>DESCRIPTION</th><th>QTY</th><th align='right'>RATE</th><th align='right'>AMOUNT</th></tr>"
                +
                rowsHtml +
                "</table>" +
                "<hr style='border:1px dashed #000;'>" +
                "<table width='100%' style='font-size:11px;'>" +
                "<tr><td>Gross Sub-Total:</td><td align='right'>Rs. " + String.format("%.2f", sub) + "</td></tr>" +
                "<tr><td>Discount (" + String.format("%.0f", discPct) + "%):</td><td align='right'>- Rs. "
                + String.format("%.2f", discAmt) + "</td></tr>" +
                "<tr><td>GST Sales Tax (5%):</td><td align='right'>+ Rs. " + String.format("%.2f", gst) + "</td></tr>" +
                "<tr style='font-size:14px; font-weight:bold;'><td>NET PAYABLE:</td><td align='right'>Rs. "
                + String.format("%.2f", grandTotal) + "</td></tr>" +
                "<tr><td>Cash Tendered:</td><td align='right'>Rs. " + String.format("%.2f", cash) + "</td></tr>" +
                "<tr><td><b>Change Returned:</b></td><td align='right'><b>Rs. " + String.format("%.2f", change)
                + "</b></td></tr>" +
                "</table>" +
                "<hr style='border:1px dashed #000;'>" +
                "<div style='text-align:center; margin-top:8px;'>" +
                "<div style='font-size:20px; letter-spacing:3px; font-weight:bold;'>||| |||| || ||||| ||| ||||</div>" +
                "<div style='font-size:9px;'>*INV-" + invNo + "-POS*</div>" +
                "<p style='font-size:10px; margin-top:6px;'>Thank You for Shopping at MegaMart!<br>No Exchange without Original Thermal Receipt within 7 Days.</p>"
                +
                "</div></body></html>";

        receiptPane.setText(html);

        DataStore.totalRevenue += grandTotal;
        DataStore.totalInvoices++;
        refreshDashboard();
    }

    private void printReceipt() {
        try {
            receiptPane.print();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open Print Dialog: " + ex.getMessage());
        }
    }

    private void refreshInventoryTable() {
        if (invTableModel == null)
            return;
        invTableModel.setRowCount(0);
        for (Product p : DataStore.products) {
            invTableModel.addRow(new Object[] { p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock() });
        }
    }

    private void refreshLookupTable() {
        if (quickLookupModel == null)
            return;
        quickLookupModel.setRowCount(0);
        for (Product p : DataStore.products) {
            quickLookupModel
                    .addRow(new Object[] { p.getId(), p.getName(), p.getCategory(), p.getPrice(), p.getStock() });
        }
    }

    private void refreshDashboard() {
        if (kpiRevenue == null)
            return;
        kpiRevenue.setText(
                "<html><div style='padding:15px;'><span style='font-size:11px; color:#64748b;'>TOTAL GROSS REVENUE</span><br><br><span style='font-size:24px; font-weight:bold; color:#0f172a;'>Rs. "
                        + String.format("%.2f", DataStore.totalRevenue) + "</span></div></html>");
        kpiOrders.setText(
                "<html><div style='padding:15px;'><span style='font-size:11px; color:#64748b;'>COMPLETED INVOICES</span><br><br><span style='font-size:24px; font-weight:bold; color:#0f172a;'>"
                        + DataStore.totalInvoices + "</span></div></html>");
        kpiProducts.setText(
                "<html><div style='padding:15px;'><span style='font-size:11px; color:#64748b;'>ACTIVE SKU PRODUCTS</span><br><br><span style='font-size:24px; font-weight:bold; color:#0f172a;'>"
                        + DataStore.products.size() + "</span></div></html>");
    }

    private void setupGlobalShortcuts() {
        JRootPane root = getRootPane();
        InputMap im = root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = root.getActionMap();

        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "F1", () -> switchTab("POS"));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), "F2", () -> switchTab("INV"));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "F3", () -> switchTab("DASH"));
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0), "F5", this::generateProfessionalReceipt);
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_P, KeyEvent.CTRL_DOWN_MASK), "CTRL_P", this::printReceipt);
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "DEL", this::removeSelectedCartItem);
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "ESC", this::clearCart);
        bindKey(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F12, 0), "F12", () -> {
            dispose();
            new LoginView().setVisible(true);
        });
    }

    private void bindKey(InputMap im, ActionMap am, KeyStroke key, String name, Runnable action) {
        im.put(key, name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }
}