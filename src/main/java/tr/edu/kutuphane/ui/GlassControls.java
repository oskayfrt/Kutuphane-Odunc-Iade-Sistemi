package tr.edu.kutuphane.ui;

import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;

/** Translucent, warm-tinted surfaces for controls over the library photograph. */
final class GlassControls {
    private GlassControls() {}

    static JTextField search(int columns) {
        JTextField input = new JTextField(columns) {
            @Override protected void paintComponent(Graphics graphics) {
                paintSurface(this, graphics, false, false, false);
                super.paintComponent(graphics);
            }
        };
        input.setOpaque(false);
        input.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        return input;
    }

    static JButton button(String text, boolean primary) {
        JButton button = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                boolean navigation = Boolean.TRUE.equals(getClientProperty("library.navigation"));
                if (!navigation || isSelected() || getModel().isRollover() || hasFocus()) {
                    paintSurface(this, graphics, primary || (navigation && isSelected()),
                            getModel().isRollover(), getModel().isPressed());
                }
                super.paintComponent(graphics);
            }
        };
        button.setOpaque(false);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setRolloverEnabled(true);
        button.setForeground(LibraryTheme.CREAM);
        button.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        if (primary) button.setFont(button.getFont().deriveFont(Font.BOLD));
        return button;
    }

    private static void paintSurface(JComponent control, Graphics graphics, boolean primary,
                                     boolean hover, boolean pressed) {
        int width = control.getWidth();
        int height = control.getHeight();
        if (width < 3 || height < 3) return;
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape shape = new RoundRectangle2D.Double(1.5, 1.5, width - 3, height - 3, 19, 19);
            Color top = primary ? new Color(146, 99, 48, 222) : new Color(107, 78, 56, 177);
            Color bottom = primary ? new Color(93, 59, 31, 231) : new Color(46, 32, 25, 196);
            if (hover && control.isEnabled()) top = top.brighter();
            if (pressed) top = top.darker();
            g.setPaint(new GradientPaint(0, 0, top, 0, height, bottom));
            g.fill(shape);
            g.setColor(control.hasFocus() ? LibraryTheme.BRONZE
                    : new Color(224, 185, 131, control.isEnabled() ? 160 : 75));
            g.setStroke(new BasicStroke(control.hasFocus() ? 2f : 1f));
            g.draw(shape);
            g.clip(shape);
            g.setPaint(new GradientPaint(0, 2, new Color(255, 229, 194, 63),
                    0, height * .47f, new Color(255, 229, 194, 0)));
            g.fillRect(0, 2, width, Math.max(1, height / 2));
        } finally { g.dispose(); }
    }
}
