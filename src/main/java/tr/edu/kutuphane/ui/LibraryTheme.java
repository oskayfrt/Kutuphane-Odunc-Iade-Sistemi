package tr.edu.kutuphane.ui;

import java.awt.Color;
import java.awt.Font;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.ColorUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

/** Shared walnut, bronze and parchment palette for the library screens. */
public final class LibraryTheme {
    static final Color BACKGROUND = new Color(27, 20, 17);
    static final Color SURFACE = new Color(47, 33, 26);
    static final Color FIELD = new Color(34, 24, 20);
    static final Color LINE = new Color(123, 91, 59);
    static final Color BRONZE = new Color(210, 169, 108);
    static final Color CREAM = new Color(249, 232, 204);
    static final Color MUTED = new Color(207, 180, 149);
    static final Color ERROR = new Color(255, 179, 148);
    static final Color ACTIVE = new Color(74, 53, 37);

    private LibraryTheme() {}

    public static void install() {
        MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme() {
            @Override protected ColorUIResource getPrimary1() { return color(LINE); }
            @Override protected ColorUIResource getPrimary2() { return color(BRONZE); }
            @Override protected ColorUIResource getPrimary3() { return color(SURFACE); }
            @Override protected ColorUIResource getSecondary1() { return color(LINE); }
            @Override protected ColorUIResource getSecondary2() { return color(MUTED); }
            @Override protected ColorUIResource getSecondary3() { return color(BACKGROUND); }
            @Override protected ColorUIResource getBlack() { return color(CREAM); }
            @Override protected ColorUIResource getWhite() { return color(FIELD); }
            @Override public ColorUIResource getMenuSelectedBackground() { return color(BRONZE); }
            @Override public ColorUIResource getMenuSelectedForeground() { return color(BACKGROUND); }
            @Override public ColorUIResource getHighlightedTextColor() { return color(BACKGROUND); }
            @Override public ColorUIResource getTextHighlightColor() { return color(BRONZE); }
        });
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (UnsupportedLookAndFeelException exception) {
            throw new IllegalStateException("Kütüphane teması yüklenemedi.", exception);
        }
        for (String key : new String[] {"Panel", "OptionPane", "MenuBar", "Menu", "MenuItem", "PopupMenu", "Button", "ComboBox", "TableHeader"}) {
            UIManager.put(key + ".background", color(SURFACE));
            UIManager.put(key + ".foreground", color(CREAM));
        }
        for (String key : new String[] {"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(key + ".background", color(FIELD));
            UIManager.put(key + ".foreground", color(CREAM));
            UIManager.put(key + ".caretForeground", color(CREAM));
            UIManager.put(key + ".border", frame(7, 10));
        }
        UIManager.put("Label.foreground", color(CREAM));
        UIManager.put("OptionPane.messageForeground", color(CREAM));
        UIManager.put("Button.select", color(LINE));
        UIManager.put("Button.focus", color(CREAM));
        UIManager.put("Button.border", frame(7, 13));
        UIManager.put("Table.background", color(FIELD));
        UIManager.put("Table.foreground", color(CREAM));
        UIManager.put("Table.gridColor", color(SURFACE));
        UIManager.put("Table.selectionBackground", color(BRONZE));
        UIManager.put("Table.selectionForeground", color(BACKGROUND));
        for (String key : new String[] {"Label", "Button", "TextField", "PasswordField", "ComboBox", "Table", "Menu", "MenuItem"}) {
            UIManager.put(key + ".font", new FontUIResource(Font.SANS_SERIF, Font.PLAIN, 14));
        }
    }

    static Border frame(int vertical, int horizontal) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE),
                BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal));
    }

    static void primary(JButton button) {
        button.setBackground(BRONZE);
        button.setForeground(BACKGROUND);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setBorder(frame(9, 16));
    }

    static void danger(JButton button) {
        button.setBackground(new Color(121, 61, 49));
        button.setForeground(CREAM);
    }

    static JLabel section(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 11f));
        label.setForeground(BRONZE);
        return label;
    }

    static JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    static JTextArea note(String text) {
        JTextArea note = new JTextArea(text, 2, 32);
        note.setFont(UIManager.getFont("Label.font"));
        note.setForeground(MUTED);
        note.setLineWrap(true);
        note.setWrapStyleWord(true);
        note.setEditable(false);
        note.setFocusable(false);
        note.setOpaque(false);
        return note;
    }

    static JLabel title(String text, int points) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(Font.SERIF, Font.BOLD, points));
        label.setForeground(CREAM);
        return label;
    }

    private static ColorUIResource color(Color value) { return new ColorUIResource(value); }
}
