package utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.FontFormatException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;

public class Theme {
    public static final Color SIDEBAR_BG = new Color(15, 23, 42);
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);
    public static final Color MAIN_BG = new Color(241, 245, 249);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color SUCCESS = new Color(16, 185, 129);
    public static final Color DANGER = new Color(239, 68, 68);
    public static final Color WARNING = new Color(245, 158, 11);
    public static final Color PURPLE = new Color(124, 58, 237);
    public static final Color TEXT_DARK = new Color(30, 41, 59);
    public static final Color TEXT_MUTED = new Color(100, 116, 139);

    private static final Font POPPINS_REGULAR = loadFont("Poppins-Regular.ttf");
    private static final Font POPPINS_BOLD = loadFont("Poppins-Bold.ttf");

    public static final Font FONT_TITLE = font(Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = font(Font.BOLD, 14);
    public static final Font FONT_REGULAR = font(Font.PLAIN, 13);
    public static final Font FONT_BOLD = font(Font.BOLD, 13);

    public static Font font(int style, int size) {
        Font face = (style & Font.BOLD) != 0 ? POPPINS_BOLD : POPPINS_REGULAR;
        return face.deriveFont(style, (float) size);
    }

    public static void installFonts() {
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

    private static Font loadFont(String fileName) {
        String resource = "/fonts/" + fileName;
        try (InputStream stream = Theme.class.getResourceAsStream(resource)) {
            if (stream == null) {
                throw new IllegalStateException("Missing Poppins font resource: " + resource);
            }
            Font loaded = Font.createFont(Font.TRUETYPE_FONT, stream);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(loaded);
            return loaded;
        } catch (FontFormatException | IOException e) {
            throw new IllegalStateException("Unable to load Poppins font resource: " + resource, e);
        }
    }

    public static JButton createButton(String text, Color bg, VectorIcon.Type iconType) {
        JButton btn = new JButton(text);
        if (iconType != null) {
            btn.setIcon(new VectorIcon(iconType, 18, Color.WHITE));
            btn.setIconTextGap(8);
        }
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 16, 10, 16));
        return btn;
    }

    public static JTextField createInput(String title) {
        JTextField tf = new JTextField();
        tf.setFont(FONT_REGULAR);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(203, 213, 225)), title),
                new EmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(FONT_REGULAR);
        table.setSelectionBackground(new Color(219, 234, 254));
        table.setSelectionForeground(TEXT_DARK);
        table.setGridColor(new Color(226, 232, 240));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setPreferredSize(new Dimension(0, 36));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setBackground(new Color(30, 41, 59));
        renderer.setForeground(Color.WHITE);
        renderer.setHorizontalAlignment(JLabel.LEFT);
        for (int i = 0; i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setHeaderRenderer(renderer);
        }
    }
}