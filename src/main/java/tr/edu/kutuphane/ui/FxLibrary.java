package tr.edu.kutuphane.ui;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import tr.edu.kutuphane.service.AccountService;
import tr.edu.kutuphane.service.AccountService.Role;
import tr.edu.kutuphane.service.AccountService.Session;
import tr.edu.kutuphane.service.BookService;
import tr.edu.kutuphane.service.LoanService;
import tr.edu.kutuphane.service.MemberService;
import tr.edu.kutuphane.service.LibraryWorkspace;

public final class FxLibrary extends Application {
    private enum Mode { SETUP, LOGIN, REGISTER }

    private BookService books;
    private MemberService members;
    private LoanService loans;
    private LibraryWorkspace work;
    private final StackPane root = new StackPane();
    private AccountService accounts;
    private Session session;
    private FxFilm film;
    private Image openBook;

    @Override public void start(Stage stage) {
        stage.setTitle("Kütüphane Ödünç ve İade Takip Sistemi");
        var screen = javafx.stage.Screen.getPrimary().getVisualBounds();
        stage.setMinWidth(Math.min(780, screen.getWidth() - 24));
        stage.setMinHeight(Math.min(580, screen.getHeight() - 48));
        Scene scene = new Scene(root, Math.min(1180, screen.getWidth() - 24),
                Math.min(740, screen.getHeight() - 48));
        scene.getStylesheets().add(getClass().getResource("library-fx.css").toExternalForm());
        scene.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ESCAPE && film != null) film.finish();
        });
        stage.setScene(scene);
        try {
            work = new LibraryWorkspace(LibraryWorkspace.defaultDirectory());
            books = work.books;
            members = work.members;
            loans = work.loans;
            accounts = new AccountService(work.directory().resolve("accounts.properties"));
            login(accounts.needsSetup() ? Mode.SETUP : Mode.LOGIN);
        } catch (IOException | IllegalArgumentException error) {
            Label message = new Label("Yerel veriler açılamadı: " + error.getMessage());
            message.setWrapText(true);
            show(message);
        }
        stage.setOnCloseRequest(event -> {
            if (work == null) return;
            try { work.save(); }
            catch (IOException error) {
                event.consume();
                new Alert(Alert.AlertType.ERROR, "Kayıt başarısız; uygulama açık tutuldu. " + error.getMessage()).showAndWait();
            }
        });
        stage.show();
        stage.centerOnScreen();
    }

    @Override public void stop() throws Exception {
        if (session != null) session.close();
        if (work != null) work.close();
    }

    private void login(Mode mode) {
        TextField username = new TextField();
        PasswordField password = new PasswordField();
        PasswordField repeat = new PasswordField();
        ComboBox<Role> role = new ComboBox<>();
        role.getItems().addAll(Role.STUDENT, Role.VISITOR);
        role.setValue(Role.STUDENT);
        Label feedback = new Label();
        feedback.setWrapText(true);
        String title = switch (mode) {
            case LOGIN -> "Giriş yap";
            case REGISTER -> "Kayıt ol";
            case SETUP -> "İlk kurulum";
        };
        Button submit = new Button(title);
        submit.getStyleClass().add("primary");
        submit.setDefaultButton(true);
        submit.setMaxWidth(Double.MAX_VALUE);
        VBox card = new VBox(12, heading(title), field("Kullanıcı adı", username), field("Şifre", password));
        card.getStyleClass().add("login");
        card.setMaxSize(395, Region.USE_PREF_SIZE);
        if (mode != Mode.LOGIN) card.getChildren().add(field("Şifreyi tekrar gir", repeat));
        if (mode == Mode.REGISTER) card.getChildren().add(field("Hesap türü", role));
        card.getChildren().addAll(feedback, submit);
        if (mode != Mode.SETUP) {
            Button change = new Button(mode == Mode.LOGIN ? "Kayıt ol" : "Girişe dön");
            change.setMaxWidth(Double.MAX_VALUE);
            change.setOnAction(event -> login(mode == Mode.LOGIN ? Mode.REGISTER : Mode.LOGIN));
            card.getChildren().add(change);
        }
        submit.setOnAction(event -> {
            char[] secret = password.getText().toCharArray();
            try {
                if (mode == Mode.LOGIN) {
                    session = accounts.login(username.getText(), secret);
                    if (session == null) {
                        feedback.setText("Kullanıcı adı veya şifre hatalı.");
                        return;
                    }
                    transition("library-login.zip", this::workspace);
                } else {
                    if (!password.getText().equals(repeat.getText())) throw new IllegalArgumentException("Şifreler eşleşmiyor.");
                    if (mode == Mode.SETUP) accounts.setupAdmin(username.getText(), secret);
                    else accounts.register(username.getText(), secret, role.getValue());
                    login(Mode.LOGIN);
                }
            } catch (IOException | IllegalArgumentException error) {
                feedback.setText(error.getMessage());
            } finally {
                Arrays.fill(secret, '\0');
            }
        });
        show(new StackPane(imageLayer(backdrop("closed-book.jpg")), card));
    }

    private void workspace() {
        boolean staff = session.role().canManageLibrary();
        String catalogueName = staff ? "Kitap yönetimi" : "Katalog";
        FxCatalog catalogue = new FxCatalog(books, staff, work);
        BorderPane layout = new BorderPane();
        layout.getStyleClass().add("library-shell");
        StackPane content = new StackPane();
        content.getStyleClass().add("workspace-host");
        layout.setCenter(content);
        VBox navigation = new VBox(6, section("KÜTÜPHANE"));
        ToggleGroup group = new ToggleGroup();
        ToggleButton home = link(navigation, group, "Ana sayfa", () -> {
            Button open = new Button(staff ? "Kitap yönetimini aç" : "Kataloğu aç");
            open.getStyleClass().add("primary");
            VBox intro = new VBox(14, heading(staff ? "Koleksiyonu yönet" : "Kütüphane kataloğu"), open);
            intro.getStyleClass().add("hero");
            ImageView cover = backdrop("welcome-book.jpg");
            if (openBook != null) cover.setImage(openBook);
            StackPane artwork = imageLayer(cover);
            HBox.setHgrow(artwork, Priority.ALWAYS);
            intro.setMinWidth(245);
            intro.setPrefWidth(320);
            intro.setAlignment(Pos.CENTER_LEFT);
            HBox hero = new HBox(intro, artwork);
            hero.getStyleClass().add("home-banner");
            hero.setMaxHeight(370);
            open.setOnAction(event -> group.getToggles().stream()
                    .filter(toggle -> catalogueName.equals(((ToggleButton) toggle).getText()))
                    .findFirst().ifPresent(toggle -> ((ToggleButton) toggle).fire()));
            VBox page = new VBox(16, hero, summary());
            hero.setMinHeight(170);
            hero.setPrefHeight(300);
            VBox.setVgrow(hero, Priority.ALWAYS);
            content.getChildren().setAll(scroll(page, true));
        });
        link(navigation, group, catalogueName, () -> {
            catalogue.refresh();
            content.getChildren().setAll(catalogue);
        });

        if (staff) {
            navigation.getChildren().add(section("YÖNETİM"));
            link(navigation, group, "Üye yönetimi", () -> content.getChildren().setAll(FxOperations.members(work)));
            link(navigation, group, "Ödünç / İade", () -> content.getChildren().setAll(FxOperations.loans(work)));
            link(navigation, group, "Bekleme kuyruğu", () -> content.getChildren().setAll(FxOperations.queue(work)));
            link(navigation, group, "İşlem geçmişi", () -> content.getChildren().setAll(FxOperations.history(work)));
            link(navigation, group, "Kayıt / Yükleme", () -> content.getChildren().setAll(FxOperations.storage(work)));
        }
        Label username = new Label(session.username());
        username.setWrapText(false);
        username.getStyleClass().add("account-name");
        Label role = section(session.role().toString());
        VBox identity = new VBox(3, username, role);
        identity.setMinWidth(0);
        HBox.setHgrow(identity, Priority.ALWAYS);
        Label arrow = new Label("▾");
        boolean admin = session.role() == Role.ADMIN;
        arrow.setVisible(admin);
        HBox accountContent = new HBox(10, identity, arrow);
        accountContent.setAlignment(Pos.CENTER_LEFT);
        ToggleButton account = new ToggleButton();
        account.setGraphic(accountContent);
        account.setAccessibleText(session.username() + " — " + session.role() + (admin ? ", hesap menüsü" : ""));
        account.getStyleClass().add("account-toggle");
        account.setMaxWidth(Double.MAX_VALUE);
        account.setMinHeight(52);
        account.setPrefHeight(52);
        account.setMaxHeight(52);
        accountContent.prefWidthProperty().bind(account.widthProperty().subtract(24));
        arrow.textProperty().bind(javafx.beans.binding.Bindings.when(account.selectedProperty()).then("▴").otherwise("▾"));
        if (!admin) account.setOnAction(event -> account.setSelected(false));
        VBox accountArea = new VBox(6);
        accountArea.getStyleClass().add("account-actions");
        if (admin) {
            Button grant = new Button("Personel yetkisi ver");
            grant.setMaxWidth(Double.MAX_VALUE);
            grant.visibleProperty().bind(account.selectedProperty());
            grant.managedProperty().bind(account.selectedProperty());
            grant.setOnAction(event -> grantStaff());
            accountArea.getChildren().add(grant);
        }
        accountArea.getChildren().add(account);
        Button logout = new Button("Çıkış yap");
        logout.setMaxWidth(Double.MAX_VALUE);
        logout.setOnAction(event -> {
            session.close();
            session = null;
            transition("library-exit.zip", () -> login(Mode.LOGIN));
        });
        ScrollPane links = scroll(navigation, false);
        VBox.setVgrow(links, Priority.ALWAYS);
        VBox sidebar = new VBox(10, heading("Kütüphane"), links, new Separator(), accountArea, logout);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(212);
        sidebar.setMinHeight(0);
        layout.setLeft(sidebar);
        layout.setMinSize(0, 0);
        home.fire();
        show(layout);
    }

    private static ScrollPane scroll(Region content, boolean fitHeight) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.getStyleClass().add("transparent-scroll");
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(fitHeight);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinSize(0, 0);
        return scroll;
    }

    private VBox summary() {
        int available = 0;
        int borrowed = 0;
        var records = books.findAll();
        for (int index = 0; index < records.size(); index++) {
            var book = records.get(index);
            available += book.availableStock();
            borrowed += book.totalStock() - book.availableStock();
        }
        return new VBox(8, section("KATALOG ÖZETİ"), new HBox(8,
                stat("Kitap kaydı", records.size()), stat("Raftaki kopya", available),
                stat("Ödünçteki kopya", borrowed)));
    }

    private static VBox stat(String title, int count) {
        Label name = section(title);
        name.setWrapText(true);
        VBox card = new VBox(4, name, new Label(Integer.toString(count)));
        card.getStyleClass().add("account-card");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    private static Label section(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("section-label");
        return label;
    }

    private void grantStaff() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.initOwner(root.getScene().getWindow());
        dialog.setTitle("Personel yetkisi ver");
        dialog.setHeaderText("Personel olarak yetkilendirilecek hesabı seç");
        dialog.setContentText("Kullanıcı adı");
        dialog.showAndWait().ifPresent(username -> {
            try {
                accounts.grantStaff(session, username);
                notice(Alert.AlertType.INFORMATION, "Personel yetkisi verildi.");
            } catch (IOException | IllegalArgumentException | SecurityException error) {
                notice(Alert.AlertType.ERROR, error.getMessage());
            }
        });
    }

    private void notice(Alert.AlertType type, String message) {
        Alert alert = new Alert(type, message);
        alert.initOwner(root.getScene().getWindow());
        alert.showAndWait();
    }

    private void transition(String asset, Runnable after) {
        ImageView frames = backdrop("library-login.zip".equals(asset) ? "closed-book.jpg" : "welcome-book.jpg");
        Button skip = new Button("Geç");
        StackPane layer = new StackPane(imageLayer(frames), skip);
        StackPane.setAlignment(skip, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(skip, new javafx.geometry.Insets(20));
        FxFilm player = new FxFilm(frames);
        film = player;
        skip.setOnAction(event -> player.finish());
        show(layer);
        player.play(asset, () -> {
            if ("library-login.zip".equals(asset) && player.hasFrame()) openBook = frames.getImage();
            film = null;
            after.run();
        });
    }

    private void show(Node view) {
        root.getChildren().setAll(view);
        FadeTransition fade = new FadeTransition(Duration.millis(180), view);
        fade.setFromValue(0.72);
        fade.setToValue(1);
        fade.play();
    }

    private ImageView backdrop(String asset) {
        ImageView image = new ImageView(new Image(getClass().getResource(asset).toExternalForm(), true));
        image.setPreserveRatio(true);
        image.setSmooth(true);
        return image;
    }

    private static StackPane imageLayer(ImageView image) {
        StackPane layer = new StackPane(image);
        layer.setMinSize(0, 0);
        image.setManaged(false);
        image.fitWidthProperty().bind(layer.widthProperty());
        image.fitHeightProperty().bind(layer.heightProperty());
        image.layoutXProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> (layer.getWidth() - image.getLayoutBounds().getWidth()) / 2,
                layer.widthProperty(), image.layoutBoundsProperty()));
        image.layoutYProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(
                () -> (layer.getHeight() - image.getLayoutBounds().getHeight()) / 2,
                layer.heightProperty(), image.layoutBoundsProperty()));
        return layer;
    }

    private static ToggleButton link(VBox box, ToggleGroup group, String title, Runnable open) {
        ToggleButton button = new ToggleButton(title);
        button.setToggleGroup(group);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add("nav");
        button.setOnAction(event -> { button.setSelected(true); open.run(); });
        box.getChildren().add(button);
        return button;
    }

    private static void module(StackPane content, String title, String status) {
        VBox page = new VBox(12, heading(title), new Label(status));
        page.getStyleClass().add("workspace");
        content.getChildren().setAll(page);
    }

    static Label heading(String text) {
        Label heading = new Label(text);
        heading.getStyleClass().add("heading");
        return heading;
    }

    static VBox field(String title, Control control) {
        Label label = new Label(title);
        label.setLabelFor(control);
        control.setMaxWidth(Double.MAX_VALUE);
        return new VBox(5, label, control);
    }
}
