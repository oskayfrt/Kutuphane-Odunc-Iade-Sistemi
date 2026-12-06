package tr.edu.kutuphane.ui;

import java.awt.Component;
import java.awt.Container;
import java.util.function.Predicate;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.service.BookService;
import static org.junit.jupiter.api.Assertions.*;

class BookPanelTest {
    @Test void editorKeepsInvalidInputAndUsesServiceForStockAndDeletion() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BookService service = new BookService();
            BookPanel panel = new BookPanel(service);
            JRootPane root = new JRootPane();
            root.setContentPane(panel);
            Component originalGlass = root.getGlassPane();
            JTable table = find(panel, JTable.class, item -> true);
            assertNull(button(panel, "Düzenle"));

            button(panel, "Kitap ekle").doClick(0);
            Container editor = (Container) root.getGlassPane();
            assertFalse(field(editor, "Kitap kimliği").isEditable());
            field(editor, "Kitap adı").setText("İnce Memed");
            field(editor, "Yazar").setText("Yaşar Kemal");
            field(editor, "ISBN").setText("9789750800001");
            field(editor, "Toplam stok").setText("-1");
            button(editor, "Kaydet").doClick(0);
            assertSame(editor, root.getGlassPane());
            assertEquals(0, service.count());
            assertEquals("İnce Memed", field(editor, "Kitap adı").getText());
            field(editor, "Toplam stok").setText("3");
            button(editor, "Kaydet").doClick(0);
            assertSame(originalGlass, root.getGlassPane());
            assertEquals("3 / 3", table.getValueAt(0, 3));
            assertFalse(table.isCellEditable(0, 0));

            service.borrowCopy("KT-000001");
            panel.refresh();
            table.setRowSelectionInterval(0, 0);
            ((JMenuItem) panel.rowActions(0).getComponent(0)).doClick(0);
            editor = (Container) root.getGlassPane();
            field(editor, "Toplam stok").setText("4");
            button(editor, "Değişiklikleri kaydet").doClick(0);
            assertEquals("3 / 4", table.getValueAt(0, 3));

            table.setRowSelectionInterval(0, 0);
            assertFalse(panel.rowActions(0).getComponent(1).isEnabled());
            assertEquals(1, service.count());
            service.returnCopy("KT-000001");
            panel.refresh();
            ((JMenuItem) panel.rowActions(0).getComponent(1)).doClick(0);
            button((Container) root.getGlassPane(), "Evet, sil").doClick(0);
            assertEquals(0, service.count());
            assertEquals("KT-000002", service.nextBookId());
        });
    }

    @Test void readOnlyCatalogPagesAndFindsByAnyField() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            BookService service = new BookService();
            for (int i = 0; i < 6; i++) {
                service.add(new Book("K" + i, i == 5 ? "İnce Memed" : "Kitap " + i,
                        i == 5 ? "Yaşar Kemal" : "Yazar", "978975080000" + i, i, i));
            }
            BookPanel panel = new BookPanel(service, false);
            JTable table = find(panel, JTable.class, item -> true);
            assertEquals(4, table.getColumnCount());
            JTextField query = field(panel, "Kitap adı, yazar veya ISBN");
            assertNull(button(panel, "Kitap ekle"));
            assertNull(button(panel, "Düzenle"));
            assertEquals(5, table.getRowCount());
            button(panel, "›").doClick(0);
            assertEquals(1, table.getRowCount());
            assertEquals("İnce Memed", table.getValueAt(0, 0));
            for (String value : new String[] {"ince", "YAŞAR", "978-9750800005"}) {
                query.setText(value);
                query.postActionEvent();
                assertEquals(1, table.getRowCount());
                assertEquals("İnce Memed", table.getValueAt(0, 0));
            }
            query.setText("olmayan");
            button(panel, "Ara").doClick(0);
            assertEquals(0, table.getRowCount());
            Object escape = query.getInputMap().get(KeyStroke.getKeyStroke("ESCAPE"));
            assertNotNull(escape);
            query.getActionMap().get(escape).actionPerformed(null);
            assertEquals("", query.getText());
            assertEquals(5, table.getRowCount());
            query.setText("olmayan");
            query.postActionEvent();
            assertEquals(0, table.getRowCount());
            button(panel, "Sorguyu temizle").doClick(0);
            assertEquals(5, table.getRowCount());
        });
    }

    private static JTextField field(Container root, String label) {
        return (JTextField) find(root, JLabel.class, item -> label.equals(item.getText())).getLabelFor();
    }

    private static JButton button(Container root, String text) {
        return find(root, JButton.class, item -> text.equals(item.getText()));
    }

    private static <T extends Component> T find(Container root, Class<T> type, Predicate<T> match) {
        for (Component component : root.getComponents()) {
            if (type.isInstance(component) && match.test(type.cast(component))) return type.cast(component);
            if (component instanceof Container child) {
                T matchInChild = find(child, type, match);
                if (matchInChild != null) return matchInChild;
            }
        }
        return null;
    }
}
