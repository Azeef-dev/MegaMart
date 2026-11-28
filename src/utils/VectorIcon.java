package utils;

import javax.swing.*;
import java.awt.*;

public class VectorIcon implements Icon {
    public enum Type {
        POS, INVENTORY, ANALYTICS, ADD, DELETE, PRINT, RECEIPT, CLEAR, LOGOUT, SEARCH, USER
    }

    private final Type type;
    private final int size;
    private final Color color;

    public VectorIcon(Type type, int size, Color color) {
        this.type = type;
        this.size = size;
        this.color = color;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.translate(x, y);

        int s = size;
        switch (type) {
            case POS:
                g2.drawRoundRect(2, 4, s - 4, s - 8, 3, 3);
                g2.drawLine(2, 9, s - 2, 9);
                g2.fillRect(5, 12, 4, 2);
                break;
            case INVENTORY:
                g2.drawRect(3, 4, s - 6, s - 7);
                g2.drawLine(3, 8, s - 3, 8);
                g2.drawLine(s / 2, 4, s / 2, 8);
                break;
            case ANALYTICS:
                g2.drawLine(3, s - 3, s - 3, s - 3);
                g2.fillRect(5, s - 9, 3, 6);
                g2.fillRect(10, s - 13, 3, 10);
                g2.fillRect(15, s - 16, 3, 13);
                break;
            case ADD:
                g2.drawLine(s / 2, 4, s / 2, s - 4);
                g2.drawLine(4, s / 2, s - 4, s / 2);
                break;
            case DELETE:
                g2.drawRect(5, 6, s - 10, s - 9);
                g2.drawLine(3, 6, s - 3, 6);
                g2.drawLine(8, 3, s - 8, 3);
                break;
            case PRINT:
                g2.drawRect(5, 3, s - 10, 5);
                g2.drawRoundRect(3, 8, s - 6, 7, 2, 2);
                g2.fillRect(6, 12, s - 12, 6);
                break;
            case RECEIPT:
                g2.drawRect(4, 2, s - 8, s - 4);
                g2.drawLine(7, 6, s - 7, 6);
                g2.drawLine(7, 10, s - 7, 10);
                g2.drawLine(7, 14, s - 10, 14);
                break;
            case CLEAR:
                g2.drawOval(3, 3, s - 6, s - 6);
                g2.drawLine(7, 7, s - 7, s - 7);
                break;
            case LOGOUT:
                g2.drawArc(3, 3, s - 6, s - 6, 45, 270);
                g2.drawLine(s / 2, 2, s / 2, s / 2);
                break;
            case SEARCH:
                g2.drawOval(3, 3, s - 9, s - 9);
                g2.drawLine(s - 7, s - 7, s - 3, s - 3);
                break;
            case USER:
                g2.drawOval(s / 2 - 4, 3, 8, 8);
                g2.drawArc(4, 12, s - 8, 8, 0, 180);
                break;
        }
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return size;
    }

    @Override
    public int getIconHeight() {
        return size;
    }
}