package tr.edu.kutuphane.ui;

import java.awt.*;
import javax.swing.*;

/** An in-window dialog used by the signed-in workspace. */
final class ModalSheet extends JPanel {
    private final JPanel card = new JPanel(new BorderLayout(0, 15));
    private final JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JRootPane root;
    private final Component previousGlass;
    private final Component previousFocus;
    private final JButton previousDefault;

    private ModalSheet(JRootPane root, String title, JComponent body) {
        super(new GridBagLayout());
        this.root = root;
        previousGlass = root.getGlassPane();
        previousFocus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        previousDefault = root.getDefaultButton();

        setOpaque(false);
        setFocusCycleRoot(true);
        setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        card.setBackground(LibraryTheme.SURFACE);
        card.setBorder(LibraryTheme.frame(22, 24));
        card.add(LibraryTheme.title(title, 28), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        actions.setOpaque(false);
        card.add(actions, BorderLayout.SOUTH);
        add(card);
        registerKeyboardAction(event -> close(), KeyStroke.getKeyStroke("ESCAPE"), WHEN_IN_FOCUSED_WINDOW);
    }

    static void open(JComponent owner, String title, JComponent body, JComponent focus,
                     JButton confirm, boolean destructive, Runnable submit) {
        JRootPane root = owner.getRootPane();
        ModalSheet sheet = new ModalSheet(root, title, body);
        JButton cancel = new JButton("Vazgeç");
        cancel.setName("sheet-cancel");
        cancel.addActionListener(event -> sheet.close());
        confirm.addActionListener(event -> submit.run());
        if (destructive) LibraryTheme.danger(confirm);
        else LibraryTheme.primary(confirm);
        sheet.actions.add(cancel);
        sheet.actions.add(confirm);
        root.setGlassPane(sheet);
        root.setDefaultButton(destructive ? cancel : confirm);
        sheet.setVisible(true);
        (focus == null ? cancel : focus).requestFocusInWindow();
    }

    static void closeFrom(JComponent component) {
        if (component.getRootPane().getGlassPane() instanceof ModalSheet sheet) sheet.close();
    }

    private void close() {
        if (root.getGlassPane() != this) return;
        boolean showPrevious = previousGlass.isVisible();
        setVisible(false);
        root.setGlassPane(previousGlass);
        previousGlass.setVisible(showPrevious);
        root.setDefaultButton(previousDefault);
        if (previousFocus != null && previousFocus.isShowing()) previousFocus.requestFocusInWindow();
    }

    @Override protected void paintComponent(Graphics graphics) {
        graphics.setColor(new Color(12, 8, 6, 180));
        graphics.fillRect(0, 0, getWidth(), getHeight());
    }
}
