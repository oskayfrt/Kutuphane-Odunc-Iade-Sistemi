package tr.edu.kutuphane.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Objects;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.datastructures.LinkedListCustom;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.model.Loan;
import tr.edu.kutuphane.model.Member;
import tr.edu.kutuphane.service.BookService;
import tr.edu.kutuphane.service.LoanService;
import tr.edu.kutuphane.service.MemberService;

/**
 * 4. kişi: Kitap, üye ve ödünç kayıtlarını UTF-8 TXT dosyalarında saklar.
 *
 * <p>Dosya biçimi (her satır bir kayıt, alanlar '|' ile ayrılır):
 * <pre>
 * books.txt   : id|title|author|isbn|totalStock|availableStock
 * members.txt : id|fullName|email
 * loans.txt   : id|bookId|memberId|borrowedDate|dueDate|returnedDate
 * </pre>
 * Tarihler ISO-8601 (yyyy-MM-dd) yazılır; iade edilmemiş ödünçte returnedDate boş bırakılır.
 *
 * <p>Kaçış kuralları: alanın içindeki '\' → "\\", '|' → "\|", satır sonu → "\n" ve "\r".
 * Bozuk satırlar atlanır ve {@link #getWarnings()} içine yazılır; dosya erişim hataları
 * ise {@link IOException} olarak çağırana iletilir.
 */
public class FileStorage {
    public static final String DEFAULT_DIRECTORY = "data";
    public static final String BOOKS_FILE = "books.txt";
    public static final String MEMBERS_FILE = "members.txt";
    public static final String LOANS_FILE = "loans.txt";

    private static final char SEPARATOR = '|';
    private static final char ESCAPE = '\\';
    private static final int BOOK_FIELDS = 6;
    private static final int MEMBER_FIELDS = 3;
    private static final int LOAN_FIELDS = 6;

    private final Path directory;
    private DynamicArray<String> warnings = new DynamicArray<>();

    /** Verileri çalışma klasöründeki data/ altında tutar. */
    public FileStorage() {
        this(Path.of(DEFAULT_DIRECTORY));
    }

    /** Verileri verilen klasörde tutar (testlerde geçici klasör verilir). */
    public FileStorage(Path directory) {
        this.directory = Objects.requireNonNull(directory, "Klasör yolu gerekli.");
    }

    public Path getBooksPath() { return directory.resolve(BOOKS_FILE); }
    public Path getMembersPath() { return directory.resolve(MEMBERS_FILE); }
    public Path getLoansPath() { return directory.resolve(LOANS_FILE); }

    /** Son okuma/geri yükleme sırasında atlanan satırların açıklamalarının kopyası. */
    public DynamicArray<String> getWarnings() {
        DynamicArray<String> copy = new DynamicArray<>();
        for (int i = 0; i < warnings.size(); i++) copy.add(warnings.get(i));
        return copy;
    }

    // ------------------------------------------------------------------ Kitap

    /** Dosyanın tüm içeriğini verilen listeyle değiştirir (ekleme, güncelleme ve silme sonrası kullanılır). */
    public void saveBooks(DynamicArray<Book> books) throws IOException {
        Objects.requireNonNull(books, "Kitap listesi gerekli.");
        DynamicArray<String> lines = new DynamicArray<>();
        for (int i = 0; i < books.size(); i++) lines.add(toLine(books.get(i)));
        writeLines(getBooksPath(), lines);
    }

    /** Kitapları okur; dosya yoksa oluşturur ve boş liste döndürür. */
    public DynamicArray<Book> loadBooks() throws IOException {
        warnings = new DynamicArray<>();
        return readBooks();
    }

    /** Dosyanın sonuna tek kitap ekler. */
    public void appendBook(Book book) throws IOException {
        appendLine(getBooksPath(), toLine(book));
    }

    /** Aynı kimlikli kaydı değiştirir. Kayıt yoksa false döner. */
    public boolean updateBook(Book book) throws IOException {
        return replaceLine(getBooksPath(), book.id(), toLine(book));
    }

    /** Verilen kimlikli kaydı dosyadan siler. Kayıt yoksa false döner. */
    public boolean deleteBook(String id) throws IOException {
        return replaceLine(getBooksPath(), id, null);
    }

    // -------------------------------------------------------------------- Üye

    public void saveMembers(DynamicArray<Member> members) throws IOException {
        Objects.requireNonNull(members, "Üye listesi gerekli.");
        DynamicArray<String> lines = new DynamicArray<>();
        for (int i = 0; i < members.size(); i++) lines.add(toLine(members.get(i)));
        writeLines(getMembersPath(), lines);
    }

    public DynamicArray<Member> loadMembers() throws IOException {
        warnings = new DynamicArray<>();
        return readMembers();
    }

    public void appendMember(Member member) throws IOException {
        appendLine(getMembersPath(), toLine(member));
    }

    public boolean updateMember(Member member) throws IOException {
        return replaceLine(getMembersPath(), member.id(), toLine(member));
    }

    public boolean deleteMember(String id) throws IOException {
        return replaceLine(getMembersPath(), id, null);
    }

    // ----------------------------------------------------------------- Ödünç

    public void saveLoans(LinkedListCustom<Loan> loans) throws IOException {
        Objects.requireNonNull(loans, "Ödünç listesi gerekli.");
        DynamicArray<String> lines = new DynamicArray<>();
        loans.forEach(loan -> lines.add(toLine(loan)));
        writeLines(getLoansPath(), lines);
    }

    public LinkedListCustom<Loan> loadLoans() throws IOException {
        warnings = new DynamicArray<>();
        return readLoans();
    }

    public void appendLoan(Loan loan) throws IOException {
        appendLine(getLoansPath(), toLine(loan));
    }

    public boolean updateLoan(Loan loan) throws IOException {
        return replaceLine(getLoansPath(), loan.id(), toLine(loan));
    }

    public boolean deleteLoan(String id) throws IOException {
        return replaceLine(getLoansPath(), id, null);
    }

    // --------------------------------------------------- Açılış / kapanış

    /** Üç servisin güncel durumunu dosyalara yazar (üç ayrı dosya, tek işlem değildir). */
    public void saveAll(BookService bookService, MemberService memberService,
                        LoanService loanService) throws IOException {
        saveBooks(bookService.findAll());
        saveMembers(memberService.findAll());
        saveLoans(loanService.findAll());
    }

    /**
     * Dosyalardaki verileri BOŞ servislere yükler. Servis sınıflarına dokunmamak için
     * yalnızca public metotlar kullanılır: üyeler → kitaplar (stok tam) → ödünçler.
     * Her ödünç yeniden oynatıldığı için kitap stokları ödünç kayıtlarıyla tutarlı olur.
     * Servisin reddettiği kayıtlar atlanır ve {@link #getWarnings()} içine yazılır.
     */
    public void restoreAll(BookService bookService, MemberService memberService,
                           LoanService loanService) throws IOException {
        warnings = new DynamicArray<>();
        DynamicArray<Member> members = readMembers();
        DynamicArray<Book> books = readBooks();
        LinkedListCustom<Loan> loans = readLoans();

        for (int i = 0; i < members.size(); i++) {
            Member member = members.get(i);
            try {
                memberService.add(member);
            } catch (IllegalArgumentException e) {
                addWarning("Üye geri yüklenemedi (" + member.id() + "): " + e.getMessage());
            }
        }
        for (int i = 0; i < books.size(); i++) {
            Book b = books.get(i);
            Book fresh = new Book(b.id(), b.title(), b.author(), b.isbn(), b.totalStock(), b.totalStock());
            try {
                bookService.add(fresh);
            } catch (IllegalArgumentException e) {
                addWarning("Kitap geri yüklenemedi (" + b.id() + "): " + e.getMessage());
            }
        }
        loans.forEach(loan -> {
            try {
                loanService.borrowBook(loan.id(), loan.bookId(), loan.memberId(),
                        loan.borrowedDate(), loan.dueDate());
                if (loan.isReturned()) loanService.returnBook(loan.id(), loan.returnedDate());
            } catch (IllegalArgumentException e) {
                addWarning("Ödünç geri yüklenemedi (" + loan.id() + "): " + e.getMessage());
            }
        });
    }

    // ------------------------------------------------------ Okuma (özel)

    private DynamicArray<Book> readBooks() throws IOException {
        Path file = getBooksPath();
        DynamicArray<String> lines = readLines(file);
        DynamicArray<Book> result = new DynamicArray<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            Book book = parseBook(line);
            if (book == null) addBadLineWarning(file, i + 1, line);
            else result.add(book);
        }
        return result;
    }

    private DynamicArray<Member> readMembers() throws IOException {
        Path file = getMembersPath();
        DynamicArray<String> lines = readLines(file);
        DynamicArray<Member> result = new DynamicArray<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            Member member = parseMember(line);
            if (member == null) addBadLineWarning(file, i + 1, line);
            else result.add(member);
        }
        return result;
    }

    private LinkedListCustom<Loan> readLoans() throws IOException {
        Path file = getLoansPath();
        DynamicArray<String> lines = readLines(file);
        LinkedListCustom<Loan> result = new LinkedListCustom<>();
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            if (line.isBlank()) continue;
            Loan loan = parseLoan(line);
            if (loan == null) addBadLineWarning(file, i + 1, line);
            else result.addLast(loan);
        }
        return result;
    }

    // ----------------------------------------------------- Satır ↔ nesne

    private static String toLine(Book b) {
        return join(b.id(), b.title(), b.author(), b.isbn(),
                String.valueOf(b.totalStock()), String.valueOf(b.availableStock()));
    }

    private static String toLine(Member m) {
        return join(m.id(), m.fullName(), m.email());
    }

    private static String toLine(Loan l) {
        String returned = l.returnedDate() == null ? "" : l.returnedDate().toString();
        return join(l.id(), l.bookId(), l.memberId(),
                l.borrowedDate().toString(), l.dueDate().toString(), returned);
    }

    /** Geçersiz satırda null döner; hata fırlatmaz. */
    private static Book parseBook(String line) {
        DynamicArray<String> f = splitLine(line);
        if (f == null || f.size() != BOOK_FIELDS) return null;
        try {
            return new Book(f.get(0), f.get(1), f.get(2), f.get(3),
                    Integer.parseInt(f.get(4).strip()), Integer.parseInt(f.get(5).strip()));
        } catch (IllegalArgumentException e) { // NumberFormatException de buna dahildir
            return null;
        }
    }

    private static Member parseMember(String line) {
        DynamicArray<String> f = splitLine(line);
        if (f == null || f.size() != MEMBER_FIELDS) return null;
        try {
            return new Member(f.get(0), f.get(1), f.get(2));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static Loan parseLoan(String line) {
        DynamicArray<String> f = splitLine(line);
        if (f == null || f.size() != LOAN_FIELDS) return null;
        if (f.get(0).isBlank() || f.get(1).isBlank() || f.get(2).isBlank()) return null;
        try {
            LocalDate borrowed = LocalDate.parse(f.get(3).strip());
            LocalDate due = LocalDate.parse(f.get(4).strip());
            String returnedText = f.get(5).strip();
            LocalDate returned = returnedText.isEmpty() ? null : LocalDate.parse(returnedText);
            if (due.isBefore(borrowed)) return null;
            if (returned != null && returned.isBefore(borrowed)) return null;
            return new Loan(f.get(0).strip(), f.get(1).strip(), f.get(2).strip(), borrowed, due, returned);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    // ------------------------------------------------ Kaçış ve ayırma

    private static String join(String... fields) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fields.length; i++) {
            if (i > 0) sb.append(SEPARATOR);
            sb.append(escape(fields[i]));
        }
        return sb.toString();
    }

    private static String escape(String value) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case ESCAPE -> sb.append("\\\\");
                case SEPARATOR -> sb.append("\\|");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Satırı alanlara ayırıp kaçışları çözer; geçersiz kaçış dizisinde null döner. */
    private static DynamicArray<String> splitLine(String line) {
        DynamicArray<String> fields = new DynamicArray<>();
        StringBuilder current = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == ESCAPE) {
                if (i + 1 >= line.length()) return null; // satır sonunda yalnız '\'
                char next = line.charAt(++i);
                switch (next) {
                    case '\\' -> current.append('\\');
                    case '|' -> current.append('|');
                    case 'n' -> current.append('\n');
                    case 'r' -> current.append('\r');
                    default -> { return null; }
                }
            } else if (c == SEPARATOR) {
                fields.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        fields.add(current.toString());
        return fields;
    }

    // ------------------------------------------------------ Dosya işlemleri

    /** Klasör ve dosya yoksa oluşturur. */
    private void ensureFile(Path file) throws IOException {
        Files.createDirectories(directory);
        if (!Files.exists(file)) {
            try {
                Files.createFile(file);
            } catch (FileAlreadyExistsException ignored) {
                // Başka biri aynı anda oluşturdu; sorun yok.
            }
        }
    }

    private DynamicArray<String> readLines(Path file) throws IOException {
        ensureFile(file);
        DynamicArray<String> lines = new DynamicArray<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (lines.isEmpty() && line.startsWith("\uFEFF")) line = line.substring(1); // Not Defteri BOM'u
                lines.add(line);
            }
        }
        return lines;
    }

    /** Önce .tmp dosyasına yazar, sonra asıl dosyanın yerine taşır; yarım kalan yazım veriyi bozmaz. */
    private void writeLines(Path file, DynamicArray<String> lines) throws IOException {
        Files.createDirectories(directory);
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                for (int i = 0; i < lines.size(); i++) {
                    writer.write(lines.get(i));
                    writer.newLine();
                }
            }
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException ignored) {
                // Asıl hata e'dir; geçici dosya silinemese de onu iletiriz.
            }
            throw e;
        }
    }

    private void appendLine(Path file, String line) throws IOException {
        ensureFile(file);
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        }
    }

    /** İlk alanı (kimlik) eşleşen ilk satırı newLine ile değiştirir; newLine null ise satırı siler. */
    private boolean replaceLine(Path file, String id, String newLine) throws IOException {
        String wanted = id == null ? "" : id.strip();
        DynamicArray<String> lines = readLines(file);
        DynamicArray<String> result = new DynamicArray<>();
        boolean found = false;
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            DynamicArray<String> fields = found ? null : splitLine(line);
            if (fields != null && fields.get(0).strip().equals(wanted)) {
                found = true;
                if (newLine != null) result.add(newLine);
            } else {
                result.add(line);
            }
        }
        if (found) writeLines(file, result);
        return found;
    }

    private void addBadLineWarning(Path file, int lineNumber, String line) {
        addWarning(file.getFileName() + " satır " + lineNumber + " atlandı (hatalı kayıt): " + line);
    }

    private void addWarning(String message) {
        warnings.add(message);
    }
}