package tr.edu.kutuphane.ui;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.service.BookService;
import tr.edu.kutuphane.service.LibraryWorkspace;
import tr.edu.kutuphane.algorithms.SearchAlgorithms;
import tr.edu.kutuphane.algorithms.SortAlgorithms;
import java.io.IOException;

final class FxCatalog extends VBox {
    private static final int PAGE_SIZE = 5;
    private final BookService service;
    private final boolean editable;
    private final TextField query = new TextField();
    private final TableView<Book> table = new TableView<>();
    private final Label status = new Label();
    private final Label pageLabel = new Label();
    private final Button previous = new Button("‹");
    private final Button next = new Button("›");
    private String activeQuery = "";
    private int page;
    private final LibraryWorkspace work;
    private final ComboBox<String> searchMode = new ComboBox<>();
    private final ComboBox<String> sortMode = new ComboBox<>();

    FxCatalog(BookService service, boolean editable) {
        this(service, editable, null);
    }

    FxCatalog(BookService service, boolean editable, LibraryWorkspace work) {
        super(12);
        this.service = service;
        this.editable = editable;
        this.work = work;
        getStyleClass().add("workspace");
        HBox header = new HBox(12, FxLibrary.heading(editable ? "Kitap yönetimi" : "Katalog"));
        if (editable) {
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Button add = new Button("Kitap ekle");
            add.getStyleClass().add("primary");
            add.setOnAction(event -> edit(null));
            header.getChildren().addAll(spacer, add);
        }
        Button search = new Button("Ara");
        search.getStyleClass().add("primary");
        search.setOnAction(event -> search());
        Button clear = new Button("Temizle");
        clear.setOnAction(event -> clearSearch());
        query.setPromptText("Kitap adı, yazar veya ISBN");
        query.setAccessibleText("Kitap adı, yazar veya ISBN");
        query.setOnAction(event -> search());
        query.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE) clearSearch();
        });
        HBox queryRow = new HBox(8, query, search, clear);
        searchMode.getItems().addAll("Genel arama", "Başlık — doğrusal", "ISBN — ikili");
        searchMode.setValue("Genel arama"); searchMode.setAccessibleText("Arama algoritması");
        sortMode.getItems().addAll("Kayıt sırası", "Başlık — merge", "Yazar — insertion", "ISBN — bubble");
        sortMode.setValue("Kayıt sırası"); sortMode.setAccessibleText("Sıralama algoritması");
        searchMode.setOnAction(event -> search());
        sortMode.setOnAction(event -> { page = 0; refresh(); });
        HBox.setHgrow(query, Priority.ALWAYS);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.getColumns().add(column("Kimlik", Book::id));
        table.getColumns().add(column("Kitap adı", Book::title));
        table.getColumns().add(column("Yazar", Book::author));
        table.getColumns().add(column("ISBN", Book::isbn));
        table.getColumns().add(column("Mevcut stok", book -> book.availableStock() + " / " + book.totalStock()));
        if (editable) addActions();
        table.getColumns().forEach(column -> column.setSortable(false));
        VBox.setVgrow(table, Priority.ALWAYS);
        previous.setAccessibleText("Önceki sayfa");
        next.setAccessibleText("Sonraki sayfa");
        previous.setOnAction(event -> { page--; refresh(); });
        next.setOnAction(event -> { page++; refresh(); });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(10, status, spacer, previous, pageLabel, next);
        getChildren().addAll(header, queryRow, new HBox(8, searchMode, sortMode), table, footer);
        refresh();
    }

    private static TableColumn<Book, String> column(String title, Function<Book, String> value) {
        TableColumn<Book, String> column = new TableColumn<>(title);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private void addActions() {
        TableColumn<Book, Book> actions = new TableColumn<>("İşlemler");
        actions.setMinWidth(80);
        actions.setMaxWidth(110);
        actions.setCellValueFactory(cell -> new javafx.beans.property.ReadOnlyObjectWrapper<>(cell.getValue()));
        actions.setCellFactory(column -> new TableCell<>() {
            @Override protected void updateItem(Book book, boolean empty) {
                super.updateItem(book, empty);
                setGraphic(null);
                if (empty || book == null) return;
                MenuItem edit = new MenuItem("Düzenle");
                edit.setOnAction(event -> edit(book));
                MenuItem delete = new MenuItem("Sil");
                delete.setDisable(book.availableStock() < book.totalStock());
                delete.setOnAction(event -> remove(book));
                MenuButton menu = new MenuButton("⋯", null, edit, delete);
                menu.setAccessibleText(book.title() + " işlemleri");
                setGraphic(menu);
            }
        });
        table.getColumns().add(actions);
    }

    private void search() {
        activeQuery = query.getText().strip();
        page = 0;
        refresh();
    }

    private void clearSearch() {
        query.clear();
        search();
        query.requestFocus();
    }

    void refresh() {
        DynamicArray<Book> matches;
        if (activeQuery.isEmpty() || "Genel arama".equals(searchMode.getValue())) matches = service.search(activeQuery);
        else if ("Başlık — doğrusal".equals(searchMode.getValue())) matches = SearchAlgorithms.linearSearchByTitle(service.findAll(), activeQuery);
        else {
            var sorted = service.findAll();
            SortAlgorithms.mergeSort(sorted, SortAlgorithms.BY_ISBN);
            int found = SearchAlgorithms.binarySearchByIsbn(sorted, activeQuery);
            matches = new DynamicArray<>();
            if (found != SearchAlgorithms.NOT_FOUND) matches.add(sorted.get(found));
        }
        if ("Başlık — merge".equals(sortMode.getValue())) SortAlgorithms.mergeSort(matches, SortAlgorithms.BY_TITLE);
        else if ("Yazar — insertion".equals(sortMode.getValue())) SortAlgorithms.insertionSort(matches, SortAlgorithms.BY_AUTHOR);
        else if ("ISBN — bubble".equals(sortMode.getValue())) SortAlgorithms.bubbleSort(matches, SortAlgorithms.BY_ISBN);
        int pages = Math.max(1, (matches.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pages - 1));
        int start = page * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, matches.size());
        table.getItems().clear();
        for (int index = start; index < end; index++) table.getItems().add(matches.get(index));
        table.setPlaceholder(new Label(activeQuery.isEmpty() ? "Katalog henüz boş." : "Aradığın kitap bulunamadı."));
        previous.setDisable(page == 0);
        next.setDisable(page == pages - 1);
        pageLabel.setText((page + 1) + " / " + pages);
        status.setText(matches.size() + " kitap kaydı");
    }

    private void edit(Book book) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.initOwner(getScene().getWindow());
        dialog.setTitle(book == null ? "Kitap ekle" : "Kitabı düzenle");
        ButtonType save = new ButtonType("Kaydet", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);
        TextField id = new TextField(book == null ? service.nextBookId() : book.id());
        id.setEditable(false);
        TextField title = new TextField(book == null ? "" : book.title());
        TextField author = new TextField(book == null ? "" : book.author());
        TextField isbn = new TextField(book == null ? "" : book.isbn());
        TextField stock = new TextField(book == null ? "1" : String.valueOf(book.totalStock()));
        Label error = new Label();
        error.setWrapText(true);
        VBox form = new VBox(8, FxLibrary.field("Kitap kimliği", id), FxLibrary.field("Kitap adı", title),
                FxLibrary.field("Yazar", author), FxLibrary.field("ISBN", isbn), FxLibrary.field("Toplam stok", stock), error);
        form.setPadding(new Insets(8));
        form.setPrefWidth(370);
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("library-fx.css").toExternalForm());
        dialog.getDialogPane().lookupButton(save).addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            try {
                int copies = Integer.parseInt(stock.getText().strip());
                if (book == null) service.add(new Book(id.getText(), title.getText(), author.getText(), isbn.getText(), copies, copies));
                else service.update(book.id(), title.getText(), author.getText(), isbn.getText(), copies);
                persist(book == null ? "Kitap eklendi: " + id.getText() : "Kitap güncellendi: " + book.id());
                if (book == null) clearSearch();
                else refresh();
            } catch (NumberFormatException invalidStock) {
                error.setText("Toplam stok için bir tam sayı gir.");
                event.consume();
            } catch (IllegalArgumentException invalidBook) {
                error.setText(invalidBook.getMessage());
                event.consume();
            }
        });
        dialog.showAndWait();
    }

    private void remove(Book book) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION, book.title() + " silinsin mi?", ButtonType.YES, ButtonType.NO);
        confirmation.initOwner(getScene().getWindow());
        confirmation.showAndWait().filter(ButtonType.YES::equals).ifPresent(answer -> {
            try {
                if (work != null) work.removeBook(book.id());
                else service.remove(book.id());
                refresh();
            } catch (IllegalArgumentException | IOException error) {
                Alert alert = new Alert(Alert.AlertType.ERROR, error.getMessage());
                alert.initOwner(getScene().getWindow());
                alert.showAndWait();
            }
        });
    }

    private void persist(String description) {
        if (work == null) return;
        try { work.changed(description); }
        catch (IOException error) {
            new Alert(Alert.AlertType.ERROR, "İşlem bellekte yapıldı, kaydedilemedi. Kayıt / Yükleme ekranından tekrar deneyin. " + error.getMessage()).showAndWait();
        }
    }
}
