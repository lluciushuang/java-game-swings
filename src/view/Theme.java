package view;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;

public class Theme {
    public static final Color BG_COLOR = new Color(25, 27, 31);
    public static final Color PANEL_COLOR = new Color(45, 48, 55);
    public static final Color PANEL_HOVER = new Color(55, 60, 70);
    public static final Color ACCENT_COLOR = new Color(65, 150, 255);
    public static final Color ACCENT_HOVER = new Color(85, 170, 255);
    public static final Color TEXT_COLOR = new Color(240, 240, 240);
    public static final Color DANGER_COLOR = new Color(220, 53, 69);
    public static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font CARD_FONT = new Font("Segoe UI", Font.BOLD, 14);

    public static JButton createButton(String text, Color color) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(12, 24, 12, 24));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setContentAreaFilled(true);
        btn.setOpaque(true);
        
        Color hover = color.brighter();
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(hover);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(color);
            }
        });
        return btn;
    }

    public static JButton createIconButton(String text, Color color) {
        JButton btn = createButton(text, color);
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }
}