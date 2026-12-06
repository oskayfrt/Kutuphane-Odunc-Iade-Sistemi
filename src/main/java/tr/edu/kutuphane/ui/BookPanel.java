package tr.edu.kutuphane.ui;

import java.awt.*;
import java.awt.event.*;
import java.util.Objects;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.service.BookService;

/** Shared catalog. Write actions are available only in the staff workspace. */
public class BookPanel extends JPanel {
    private static final int PAGE_SIZE = 5;
    private static final String RESULTS = "results";
    private static final String EMPTY = "empty";
    private final BookService service;
    private final JTextField query = GlassControls.search(16);
    private static final int ACTION_COLUMN = 4;
    private final JButton previous = GlassControls.button("‹", false);
    private final JButton next = GlassControls.button("›", false);
    private final JLabel resultCount = LibraryTheme.muted("");
    private final JLabel recordRange = LibraryTheme.muted("");
    private final JLabel pageNumber = LibraryTheme.muted("");
    private final JLabel emptyTitle = LibraryTheme.title("", 23);
    private final JLabel emptyHint = LibraryTheme.muted("");
    private final JLabel feedback = LibraryTheme.muted(" ");
    private final JButton clearEmpty = GlassControls.button("Sorguyu temizle", false);
    private final BookTableModel model;
    private final JTable table;
    private final CardLayout resultLayout = new CardLayout();
    private final JPanel results = new JPanel(resultLayout);
    private final JScrollPane catalogScroll;
    private final JPanel emptySurface = new JPanel(new GridBagLayout());
    private final TableColumn authorColumn;
    private final JPanel toolbar = new JPanel(new BorderLayout(0, 13)) {
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            try {
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(new Color(27, 20, 17, 222));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g.setColor(new Color(210, 169, 108, 87));
                g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            } finally { g.dispose(); }
        }
    };
    private final JLabel subtitle = LibraryTheme.muted("");
    private String activeQuery = "";
    private int page;
    private boolean compact;

    public BookPanel(BookService service) { this(service, true); }

    public BookPanel(BookService service, boolean editable) {
        super(new BorderLayout(0, 12));
        this.service = Objects.requireNonNull(service);
        model = new BookTableModel(editable);
        table = new JTable(model) {
            @Override public String getToolTipText(MouseEvent event) {
                int col = columnAtPoint(event.getPoint());
                int row = rowAtPoint(event.getPoint());
                if (row >= 0 && col >= 0 && convertColumnIndexToModel(col) == ACTION_COLUMN)
                    return model.bookAt(convertRowIndexToModel(row)).title() + " için işlemler";
                return super.getToolTipText(event);
            }
        };
        catalogScroll = new JScrollPane(table);
        authorColumn = table.getColumnModel().getColumn(1);
        setBackground(LibraryTheme.BACKGROUND);
        add(toolbar(editable), BorderLayout.NORTH);
        add(resultSurface(), BorderLayout.CENTER);
        add(pagination(), BorderLayout.SOUTH);
        query.addActionListener(event -> runSearch());
        query.getInputMap().put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "clearBookSearch");
        query.getActionMap().put("clearBookSearch", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) {
                clearSearch();
            }
        });
        clearEmpty.addActionListener(event -> clearSearch());
        previous.addActionListener(event -> changePage(-1));
        next.addActionListener(event -> changePage(1));
        if (editable) setupRowActions();
        refresh();
    }

    private JPanel toolbar(boolean editable) {
        JPanel top = toolbar;
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(12, 15, 10, 15));
        JPanel heading = new JPanel(new BorderLayout(14, 0));
        heading.setOpaque(false);
        JPanel words = column();
        words.add(LibraryTheme.section(editable ? "KOLEKSİYON YÖNETİMİ" : "KİTAP KOLEKSİYONU"));
        words.add(Box.createVerticalStrut(4));
        words.add(LibraryTheme.title(editable ? "Kitap yönetimi" : "Katalog", 34));
        subtitle.setText(editable ? "Kitap kayıtlarını ve kopya stoklarını yönet."
                : "Koleksiyonda kitap adı, yazar veya ISBN ile ara.");
        subtitle.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        subtitle.setForeground(LibraryTheme.CREAM);
        words.add(subtitle);
        heading.add(words, BorderLayout.CENTER);
        if (editable) {
            JButton add = GlassControls.button("Kitap ekle", true);
            add.addActionListener(event -> showEditor(null));
            heading.add(rightActions(add), BorderLayout.EAST);
        } else {
            heading.add(LibraryTheme.section("SALT OKUNUR"), BorderLayout.EAST);
        }
        top.add(heading, BorderLayout.NORTH);

        JPanel search = new JPanel(new BorderLayout(10, 5));
        search.setOpaque(false);
        JLabel hint = new JLabel("Kitap adı, yazar veya ISBN");
        hint.setForeground(LibraryTheme.CREAM);
        hint.setFont(hint.getFont().deriveFont(Font.BOLD));
        hint.setLabelFor(query);
        search.add(hint, BorderLayout.NORTH);
        search.add(query, BorderLayout.CENTER);
        JButton find = GlassControls.button("Ara", true);
        find.addActionListener(event -> runSearch());
        JButton clear = GlassControls.button("Temizle", false);
        clear.addActionListener(event -> clearSearch());
        search.add(rightActions(find, clear), BorderLayout.EAST);
        top.add(search, BorderLayout.CENTER);

        JPanel status = new JPanel(new BorderLayout(8, 0));
        status.setOpaque(false);
        status.add(resultCount, BorderLayout.WEST);
        if (!editable) status.add(LibraryTheme.muted("Stok: rafta / toplam"), BorderLayout.EAST);
        top.add(status, BorderLayout.SOUTH);
        return top;
    }

    private JPanel resultSurface() {
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(42);
        table.setFillsViewportHeight(true);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension());
        table.setDefaultRenderer(String.class, new CatalogCell());
        int[] widths = {270, 160, 155, 105};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JTableHeader header = table.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable source, Object value,
                    boolean selected, boolean focus, int row, int column) {
                super.getTableCellRendererComponent(source, value, false, false, row, column);
                setBackground(LibraryTheme.ACTIVE);
                setForeground(LibraryTheme.MUTED);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 6));
                return this;
            }
        });
        catalogScroll.setBorder(BorderFactory.createEmptyBorder());
        catalogScroll.getViewport().setBackground(LibraryTheme.SURFACE);
        results.add(catalogScroll, RESULTS);

        JPanel empty = emptySurface;
        empty.setBackground(LibraryTheme.SURFACE);
        JPanel callout = column();
        for (JComponent item : new JComponent[] {emptyTitle, emptyHint, clearEmpty}) {
            item.setAlignmentX(CENTER_ALIGNMENT);
            callout.add(item);
            if (item != clearEmpty) callout.add(Box.createVerticalStrut(10));
        }
        empty.add(callout);
        results.add(empty, EMPTY);
        return results;
    }

    void setPhotoBackground(boolean enabled) {
        setOpaque(!enabled);
        results.setOpaque(!enabled);
        emptySurface.setOpaque(!enabled);
        catalogScroll.setOpaque(!enabled);
        catalogScroll.getViewport().setOpaque(!enabled);
        table.setOpaque(!enabled);
    }

    private JPanel pagination() {
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.setOpaque(false);
        footer.add(recordRange, BorderLayout.WEST);
        previous.getAccessibleContext().setAccessibleName("Önceki sayfa");
        next.getAccessibleContext().setAccessibleName("Sonraki sayfa");
        footer.add(rightActions(previous, pageNumber, next), BorderLayout.EAST);
        footer.add(feedback, BorderLayout.CENTER);
        return footer;
    }

    private void runSearch() {
        activeQuery = query.getText().strip();
        page = 0;
        feedback.setText(" ");
        refresh();
    }

    private void clearSearch() {
        query.setText("");
        runSearch();
        query.requestFocusInWindow();
    }

    public void refresh() {
        model.matches = service.search(activeQuery);
        page = Math.min(page, pageCount() - 1);
        showResults();
    }

    private void changePage(int direction) {
        int updated = page + direction;
        if (updated < 0 || updated >= pageCount()) return;
        page = updated;
        feedback.setText(" ");
        showResults();
    }

    private int pageCount() { return Math.max(1, (model.matches.size() + PAGE_SIZE - 1) / PAGE_SIZE); }

    private void showResults() {
        table.clearSelection();
        model.start = page * PAGE_SIZE;
        model.fireTableDataChanged();
        catalogScroll.getViewport().setViewPosition(new Point());
        int count = model.matches.size();
        if (count == 0) {
            boolean filtered = !activeQuery.isEmpty();
            emptyTitle.setText(filtered ? "Aradığın kitap bulunamadı." : "Katalog henüz boş.");
            emptyHint.setText(filtered ? "Başka bir kelime veya ISBN dene." : "Kitaplar eklendiğinde burada görünecek.");
            clearEmpty.setVisible(filtered);
        }
        resultLayout.show(results, count == 0 ? EMPTY : RESULTS);
        recordRange.setText(count == 0 ? "0 kayıt" : (model.start + 1) + "–" + (model.start + model.getRowCount()) + " / " + count + " kayıt");
        pageNumber.setText((page + 1) + " / " + pageCount());
        previous.setEnabled(page > 0);
        next.setEnabled(page + 1 < pageCount());
        resultCount.setText(count + " kitap kaydı");
    }

    private void setupRowActions() {
        TableColumn action = table.getColumnModel().getColumn(ACTION_COLUMN);
        action.setMinWidth(68);
        action.setMaxWidth(75);
        action.setPreferredWidth(72);
        JPanel cell = new JPanel(new GridBagLayout());
        JLabel dots = new JLabel("⋯", SwingConstants.CENTER);
        dots.setFont(dots.getFont().deriveFont(Font.BOLD, 18f));
        dots.setForeground(LibraryTheme.CREAM);
        dots.setPreferredSize(new Dimension(34, 28));
        cell.add(dots);
        action.setCellRenderer((source, value, selected, focused, row, column) -> {
            cell.setBackground(rowBackground(selected, row));
            dots.setBorder(BorderFactory.createLineBorder(focused ? LibraryTheme.BRONZE : LibraryTheme.LINE));
            return cell;
        });
        ToolTipManager.sharedInstance().registerComponent(table);
        table.getAccessibleContext().setAccessibleDescription("Satır işlemlerini açmak için Shift+F10 tuşuna basın.");
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent event) {
                int col = table.columnAtPoint(event.getPoint());
                if (SwingUtilities.isLeftMouseButton(event) && col >= 0
                        && table.convertColumnIndexToModel(col) == ACTION_COLUMN) {
                    showRowActions(table.rowAtPoint(event.getPoint()));
                }
            }
        });
        for (String key : new String[]{"shift F10", "CONTEXT_MENU", "SPACE", "ENTER"}) {
            KeyStroke stroke = KeyStroke.getKeyStroke(key);
            InputMap input = table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
            Object previousKey = input.get(stroke);
            Action fallback = previousKey == null ? null : table.getActionMap().get(previousKey);
            String actionKey = "rowActions:" + key;
            input.put(stroke, actionKey);
            table.getActionMap().put(actionKey, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent event) {
                    int col = table.getColumnModel().getSelectionModel().getLeadSelectionIndex();
                    boolean onAction = col >= 0 && col < table.getColumnCount()
                            && table.convertColumnIndexToModel(col) == ACTION_COLUMN;
                    if (onAction || key.equals("shift F10") || key.equals("CONTEXT_MENU")) showRowActions(table.getSelectedRow());
                    else if (fallback != null) fallback.actionPerformed(event);
                }
            });
        }
    }

    private void showRowActions(int row) {
        if (row < 0 || row >= table.getRowCount()) return;
        int column = table.convertColumnIndexToView(ACTION_COLUMN);
        table.changeSelection(row, column, false, false);
        Rectangle cell = table.getCellRect(row, column, true);
        JPopupMenu menu = rowActions(table.convertRowIndexToModel(row));
        Rectangle visible = table.getVisibleRect();
        Dimension size = menu.getPreferredSize();
        int below = cell.y + cell.height;
        int y = below + size.height > visible.y + visible.height ? cell.y - size.height : below;
        menu.show(table, Math.max(visible.x, cell.x + (cell.width + 34) / 2 - size.width), y);
    }

    JPopupMenu rowActions(int row) {
        Book book = model.bookAt(row);
        JPopupMenu menu = new JPopupMenu();
        menu.setBorder(LibraryTheme.frame(5, 5));
        menu.getAccessibleContext().setAccessibleName(book.title() + " için işlemler");
        JMenuItem edit = new JMenuItem("Düzenle");
        edit.addActionListener(event -> showEditor(book));
        JMenuItem delete = new JMenuItem("Sil");
        delete.setForeground(LibraryTheme.ERROR);
        delete.setEnabled(book.availableStock() == book.totalStock());
        delete.addActionListener(event -> confirmRemoval(book));
        for (JMenuItem item : new JMenuItem[]{edit, delete}) {
            item.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
            item.setPreferredSize(new Dimension(182, 32));
            menu.add(item);
        }
        if (!delete.isEnabled()) {
            JLabel reason = LibraryTheme.muted("Ödünçte kopyası var");
            reason.setBorder(BorderFactory.createEmptyBorder(4, 10, 7, 10));
            menu.add(reason);
        }
        return menu;
    }

    private static Color rowBackground(boolean selected, int row) {
        return selected ? LibraryTheme.ACTIVE : row % 2 == 0 ? LibraryTheme.SURFACE : LibraryTheme.FIELD;
    }

    private void showEditor(Book book) {
        boolean creating = book == null;
        JPanel fields = column();
        fields.add(LibraryTheme.muted("Zorunlu alanları doldur. Stok tam sayı olmalıdır."));
        fields.add(Box.createVerticalStrut(13));
        JTextField id = new JTextField(creating ? service.nextBookId() : book.id(), 18);
        id.setEditable(false);
        JTextField stock = new JTextField(creating ? "1" : String.valueOf(book.totalStock()), 7);
        JTextField title = new JTextField(creating ? "" : book.title(), 23);
        JTextField author = new JTextField(creating ? "" : book.author(), 18);
        JTextField isbn = new JTextField(creating ? "" : book.isbn(), 18);
        fields.add(paired(field("Kitap kimliği", id), field("Toplam stok", stock)));
        fields.add(Box.createVerticalStrut(12));
        fields.add(field("Kitap adı", title));
        fields.add(Box.createVerticalStrut(12));
        fields.add(paired(field("Yazar", author), field("ISBN", isbn)));
        fields.add(Box.createVerticalStrut(10));
        JTextArea message = LibraryTheme.note(creating ? "Kitap kimliğini sistem atar." : "Kitap kimliği sabittir.");
        message.setAlignmentX(LEFT_ALIGNMENT);
        fields.add(message);
        JButton save = new JButton(creating ? "Kaydet" : "Değişiklikleri kaydet");
        ModalSheet.open(this, creating ? "Yeni kitap ekle" : "Kitap düzenle", fields, title, save, false, () -> {
            try {
                stock.setBorder(LibraryTheme.frame(7, 10));
                int quantity;
                try { quantity = Integer.parseInt(stock.getText().strip()); }
                catch (NumberFormatException invalid) {
                    highlightStock(stock);
                    throw new IllegalArgumentException("Stok geçerli bir tam sayı olmalıdır.");
                }
                if (quantity < 0 || (!creating && quantity < book.totalStock() - book.availableStock())) {
                    highlightStock(stock);
                    throw new IllegalArgumentException(quantity < 0 ? "Stok 0 veya daha büyük olmalı."
                            : "Toplam stok ödünçteki kopya sayısından az olamaz.");
                }
                if (creating) service.add(new Book(id.getText(), title.getText(), author.getText(), isbn.getText(), quantity, quantity));
                else service.update(book.id(), title.getText(), author.getText(), isbn.getText(), quantity);
                ModalSheet.closeFrom(save);
                if (creating) {
                    query.setText("");
                    activeQuery = "";
                    page = (service.count() - 1) / PAGE_SIZE;
                }
                feedback.setForeground(LibraryTheme.BRONZE);
                feedback.setText(creating ? "Kitap eklendi." : "Değişiklikler kaydedildi.");
                refresh();
            } catch (IllegalArgumentException exception) {
                message.setForeground(LibraryTheme.ERROR);
                message.setText(exception.getMessage());
            }
        });
    }

    private void confirmRemoval(Book book) {
        JPanel details = column();
        JLabel name = new JLabel(book.title());
        name.putClientProperty("html.disable", true);
        details.add(name);
        details.add(Box.createVerticalStrut(6));
        JLabel identity = LibraryTheme.muted(book.author() + " · " + book.id());
        identity.putClientProperty("html.disable", true);
        details.add(identity);
        details.add(Box.createVerticalStrut(16));
        JTextArea message = LibraryTheme.note("Bu işlem kitap kaydını kaldırır. Silinen kayıt geri alınamaz.");
        message.setAlignmentX(LEFT_ALIGNMENT);
        details.add(message);
        JButton confirm = new JButton("Evet, sil");
        ModalSheet.open(this, "Kitap kaydı silinsin mi?", details, null, confirm, true, () -> {
            try {
                service.remove(book.id());
                ModalSheet.closeFrom(confirm);
                feedback.setForeground(LibraryTheme.BRONZE);
                feedback.setText("Kitap kaydı silindi.");
                refresh();
            } catch (IllegalArgumentException exception) {
                message.setForeground(LibraryTheme.ERROR);
                message.setText(exception.getMessage());
            }
        });
    }

    @Override public void doLayout() {
        boolean small = getWidth() < 635;
        if (compact != small) {
            compact = small;
            ((BorderLayout) toolbar.getLayout()).setVgap(small ? 8 : 13);
            subtitle.setVisible(!small);
            if (small) table.removeColumn(authorColumn);
            else {
                table.addColumn(authorColumn);
                table.moveColumn(table.getColumnCount() - 1, 1);
            }
            table.getColumnModel().getColumn(0).setHeaderValue(small ? "Kitap adı / yazar" : "Kitap adı");
            table.getColumnModel().getColumn(table.convertColumnIndexToView(3)).setHeaderValue(small ? "Stok" : "Mevcut stok");
            int[] widths = small ? new int[]{185, 160, 138, 60} : new int[]{270, 160, 155, 105};
            for (int i = 0; i < widths.length; i++) {
                int visibleColumn = table.convertColumnIndexToView(i);
                if (visibleColumn >= 0) table.getColumnModel().getColumn(visibleColumn).setPreferredWidth(widths[i]);
            }
            table.getTableHeader().repaint();
            table.setRowHeight(small ? 40 : 42);
        }
        super.doLayout();
    }

    private static void highlightStock(JTextField stock) {
        stock.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LibraryTheme.ERROR),
                BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        stock.requestFocusInWindow();
    }

    private static JPanel field(String caption, JTextField input) {
        JPanel row = new JPanel(new BorderLayout(0, 5));
        row.setOpaque(false);
        JLabel label = LibraryTheme.muted(caption);
        label.setLabelFor(input);
        row.add(label, BorderLayout.NORTH);
        row.add(input, BorderLayout.CENTER);
        row.setAlignmentX(LEFT_ALIGNMENT);
        return row;
    }

    private static JPanel paired(JPanel left, JPanel right) {
        JPanel pair = new JPanel(new GridLayout(1, 2, 14, 0));
        pair.setOpaque(false);
        pair.setAlignmentX(LEFT_ALIGNMENT);
        pair.add(left);
        pair.add(right);
        return pair;
    }

    private static JPanel column() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private static JPanel rightActions(JComponent... controls) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gap = new GridBagConstraints();
        for (JComponent control : controls) {
            panel.add(control, gap);
            gap.insets = new Insets(0, 8, 0, 0);
        }
        return panel;
    }

    private static String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private final class CatalogCell extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable source, Object value,
                boolean selected, boolean focus, int row, int column) {
            super.getTableCellRendererComponent(source, value, selected, focus, row, column);
            int field = source.convertColumnIndexToModel(column);
            setFont(source.getFont().deriveFont(compact ? 12f : 14f));
            putClientProperty("html.disable", true);
            setBackground(rowBackground(selected, row));
            setForeground(field == 3 ? LibraryTheme.BRONZE : LibraryTheme.CREAM);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, selected || focus ? 1 : 0, 0, LibraryTheme.BRONZE),
                    BorderFactory.createEmptyBorder(0, 10, 0, 6)));
            if (compact && field == 0) {
                Book book = model.bookAt(row);
                putClientProperty("html.disable", false);
                setText("<html>" + escape(book.title()) + "<br><font color='#cfb495'>" + escape(book.author()) + "</font></html>");
            } else {
                setText((String) value);
            }
            return this;
        }
    }

    private static final class BookTableModel extends AbstractTableModel {
        private static final String[] COLUMNS = {"Kitap adı", "Yazar", "ISBN", "Mevcut stok", "İşlemler"};
        private final boolean editable;
        BookTableModel(boolean editable) { this.editable = editable; }
        private DynamicArray<Book> matches = new DynamicArray<>();
        private int start;
        private Book bookAt(int row) { return matches.get(start + row); }
        @Override public int getRowCount() { return Math.max(0, Math.min(PAGE_SIZE, matches.size() - start)); }
        @Override public int getColumnCount() { return editable ? COLUMNS.length : ACTION_COLUMN; }
        @Override public Class<?> getColumnClass(int column) { return String.class; }
        @Override public String getColumnName(int column) { return COLUMNS[column]; }
        @Override public Object getValueAt(int row, int column) {
            Book book = bookAt(row);
            return switch (column) {
                case 0 -> book.title();
                case 1 -> book.author();
                case 2 -> book.isbn();
                case 3 -> book.availableStock() + " / " + book.totalStock();
                case ACTION_COLUMN -> book.title() + " için işlemler";
                default -> throw new IndexOutOfBoundsException(column);
            };
        }
    }
}
