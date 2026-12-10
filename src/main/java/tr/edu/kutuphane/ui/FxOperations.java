package tr.edu.kutuphane.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;
import tr.edu.kutuphane.model.*;
import tr.edu.kutuphane.service.LibraryWorkspace;

/** JavaFX işlem ekranları aynı LibraryWorkspace servislerini kullanır. */
final class FxOperations {
    @FunctionalInterface private interface Action { void execute() throws IOException; }
    private FxOperations() { }

    static Node members(LibraryWorkspace work) {
        TextField id = input("Üye numarası"), name = input("Ad soyad"), email = input("E-posta"), query = input("Üye adı veya numarası ara");
        Label status = feedback();
        TableView<Member> table = table();
        table.getColumns().add(column("Numara", Member::id));
        table.getColumns().add(column("Ad soyad", Member::fullName));
        table.getColumns().add(column("E-posta", Member::email));
        Runnable refresh = () -> {
            table.getItems().clear();
            var values = work.members.searchByName(query.getText());
            var exact = work.members.findById(query.getText());
            if (exact != null) table.getItems().add(exact);
            else for (int i = 0; i < values.size(); i++) table.getItems().add(values.get(i));
        };
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, selected) -> {
            if (selected != null) { id.setText(selected.id()); name.setText(selected.fullName()); email.setText(selected.email()); }
        });
        Button add = button("Üye ekle", () -> run(() -> work.addMember(new Member(id.getText(), name.getText(), email.getText())), refresh, status));
        Button update = button("Üyeyi güncelle", () -> run(() -> work.updateMember(selected(table).id(), name.getText(), email.getText()), refresh, status));
        Button remove = button("Üyeyi sil", () -> {
            Member member = table.getSelectionModel().getSelectedItem();
            if (member == null) { status.setText("Önce tablodan bir üye seçin."); return; }
            if (confirm("Üye silinsin mi?", member.fullName())) run(() -> work.removeMember(member.id()), refresh, status);
        });
        Button clear = button("Formu temizle", () -> { table.getSelectionModel().clearSelection(); id.clear(); name.clear(); email.clear(); });
        query.textProperty().addListener((obs, old, value) -> refresh.run());
        VBox result = pane("Üye yönetimi", new HBox(10, FxLibrary.field("Üye numarası", id), FxLibrary.field("Ad soyad", name), FxLibrary.field("E-posta", email)),
                new HBox(8, add, update, remove, clear), query, table, status);
        refresh.run(); return result;
    }

    static Node loans(LibraryWorkspace work) {
        ComboBox<Book> books = bookChoice(work);
        ComboBox<Member> members = memberChoice(work);
        Spinner<Integer> days = new Spinner<>(1, 365, 14);
        days.setAccessibleText("Ödünç süresi gün");
        Label status = feedback();
        CheckBox active = new CheckBox("Yalnız aktif ödünçler"); active.setSelected(true);
        TableView<Loan> table = table();
        table.getColumns().add(column("İşlem", Loan::id));
        table.getColumns().add(column("Kitap", loan -> bookName(work, loan.bookId())));
        table.getColumns().add(column("Üye", loan -> memberName(work, loan.memberId())));
        table.getColumns().add(column("Son teslim", loan -> String.valueOf(loan.dueDate())));
        table.getColumns().add(column("Durum", loan -> loan.isReturned() ? "İade: " + loan.returnedDate() : "Aktif"));
        table.getColumns().add(column("Gecikme (gün)", loan -> String.valueOf(loan.overdueDays(LocalDate.now()))));
        Runnable refresh = () -> {
            table.getItems().clear();
            var values = active.isSelected() ? work.loans.findActiveLoans() : work.loans.findAll();
            values.forEach(value -> table.getItems().add(value));
            refillBooks(books, work);
        };
        Button borrow = button("Ödünç ver", () -> run(() -> work.borrow(require(books).id(), require(members).id(), days.getValue()), refresh, status));
        Button giveBack = button("Seçili kitabı iade al", () -> run(() -> work.returnLoan(selected(table).id()), refresh, status));
        active.setOnAction(event -> refresh.run());
        refresh.run();
        return pane("Ödünç / İade", new HBox(10, FxLibrary.field("Kitap", books), FxLibrary.field("Üye", members), FxLibrary.field("Süre (gün)", days)),
                new HBox(8, borrow, giveBack, active), new Label("Stok yoksa Bekleme kuyruğu ekranından talep ekleyin."), table, status);
    }

    static Node queue(LibraryWorkspace work) {
        ComboBox<Book> books = bookChoice(work);
        ComboBox<Member> members = memberChoice(work);
        Label status = feedback();
        TableView<LibraryWorkspace.WaitRequest> table = table();
        table.getColumns().add(column("Kitap", request -> bookName(work, request.bookId())));
        table.getColumns().add(column("Üye", request -> memberName(work, request.memberId())));
        Runnable refresh = () -> {
            table.getItems().clear();
            var values = work.waiting();
            for (int i = 0; i < values.size(); i++) table.getItems().add(values.get(i));
            refillBooks(books, work);
        };
        Button add = button("Kuyruğa ekle", () -> run(() -> work.enqueue(require(books).id(), require(members).id()), refresh, status));
        Button fulfill = button("Seçili talebe ödünç ver", () -> run(() -> work.fulfillWaiting(selected(table)), refresh, status));
        Button cancel = button("Talebi iptal et", () -> run(() -> work.cancelWaiting(selected(table)), refresh, status));
        refresh.run();
        return pane("Bekleme kuyruğu — FIFO", new Label("Üstteki talep önce gelir. Her kitap için ilk bekleyen üye önceliklidir; iade sonrası talebi seçip ödünç verin."),
                new HBox(10, FxLibrary.field("Kitap", books), FxLibrary.field("Üye", members)), new HBox(8, add, fulfill, cancel), table, status);
    }

    static Node history(LibraryWorkspace work) {
        ListView<String> list = new ListView<>();
        var values = work.history();
        for (int i = 0; i < values.size(); i++) list.getItems().add(values.get(i));
        VBox.setVgrow(list, Priority.ALWAYS);
        return pane("İşlem geçmişi — LIFO", new Label("En son işlem üsttedir. StackCustom kullanılır; geçmişi görüntülemek kayıtları tüketmez."), list);
    }

    static Node storage(LibraryWorkspace work) {
        Label status = feedback();
        Label path = new Label(work.directory().toString()); path.setWrapText(true);
        Button save = button("Şimdi kaydet", () -> run(work::save, () -> { }, status));
        return pane("Kayıt / Yükleme", new Label("Veriler açılışta yüklenir, başarılı değişikliklerden sonra otomatik kaydedilir."), path, save,
                new Label("Kitap, üye, ödünç, bekleme kuyruğu ve işlem geçmişi bu kullanıcıya ait klasörde saklanır."),
                new Label("Yeniden yüklemek için uygulamayı kapatıp açın. Çalışan belleğe ikinci kez yükleme yapılmaz."), status);
    }

    private static <T> TableView<T> table() {
        TableView<T> table = new TableView<>(); table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Kayıt yok.")); VBox.setVgrow(table, Priority.ALWAYS); return table;
    }
    private static <T> TableColumn<T, String> column(String label, Function<T, String> value) {
        TableColumn<T, String> result = new TableColumn<>(label);
        result.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        result.setSortable(false); return result;
    }
    private static VBox pane(String title, Node... children) {
        VBox result = new VBox(12, FxLibrary.heading(title)); result.getStyleClass().add("workspace");
        result.getChildren().addAll(children); return result;
    }
    private static TextField input(String label) {
        TextField result = new TextField(); result.setPromptText(label); result.setAccessibleText(label); return result;
    }
    private static Label feedback() { Label label = new Label(); label.setWrapText(true); return label; }
    private static Button button(String label, Runnable action) { Button result = new Button(label); result.setOnAction(event -> action.run()); return result; }
    private static <T> T selected(TableView<T> table) {
        T selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) throw new IllegalArgumentException("Önce tablodan bir kayıt seçin."); return selected;
    }
    private static <T> T require(ComboBox<T> choice) {
        if (choice.getValue() == null) throw new IllegalArgumentException("Kitap ve üye seçimi yapın."); return choice.getValue();
    }
    private static void run(Action action, Runnable refresh, Label status) {
        try { action.execute(); refresh.run(); status.setText("İşlem tamamlandı ve kaydedildi."); }
        catch (IOException error) { refresh.run(); status.setText("Kayıt başarısız; bellekteki değişiklik henüz diskte olmayabilir. Kayıt / Yükleme ekranından yeniden deneyin. " + error.getMessage()); }
        catch (IllegalArgumentException error) { status.setText(error.getMessage()); }
    }
    private static boolean confirm(String title, String text) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, ButtonType.YES, ButtonType.NO); alert.setTitle(title);
        return alert.showAndWait().filter(ButtonType.YES::equals).isPresent();
    }
    private static ComboBox<Book> bookChoice(LibraryWorkspace work) {
        ComboBox<Book> result = new ComboBox<>(); result.setAccessibleText("Kitap seçimi"); result.setPrefWidth(300);
        result.setConverter(converter(book -> book.id() + " — " + book.title() + " (" + book.availableStock() + ")"));
        refillBooks(result, work); return result;
    }
    private static void refillBooks(ComboBox<Book> result, LibraryWorkspace work) {
        result.getItems().clear(); var values = work.books.findAll();
        for (int i = 0; i < values.size(); i++) result.getItems().add(values.get(i));
    }
    private static ComboBox<Member> memberChoice(LibraryWorkspace work) {
        ComboBox<Member> result = new ComboBox<>(); result.setAccessibleText("Üye seçimi"); result.setPrefWidth(240);
        result.setConverter(converter(member -> member.id() + " — " + member.fullName()));
        var values = work.members.findAll(); for (int i = 0; i < values.size(); i++) result.getItems().add(values.get(i)); return result;
    }
    private static <T> StringConverter<T> converter(Function<T, String> label) {
        return new StringConverter<>() {
            public String toString(T value) { return value == null ? "" : label.apply(value); }
            public T fromString(String value) { throw new UnsupportedOperationException(); }
        };
    }
    private static String bookName(LibraryWorkspace work, String id) { Book book = work.books.findById(id); return book == null ? id : id + " — " + book.title(); }
    private static String memberName(LibraryWorkspace work, String id) { Member member = work.members.findById(id); return member == null ? id : id + " — " + member.fullName(); }
}
