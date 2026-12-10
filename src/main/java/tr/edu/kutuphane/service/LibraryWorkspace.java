package tr.edu.kutuphane.service;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Base64;
import tr.edu.kutuphane.datastructures.*;
import tr.edu.kutuphane.model.*;
import tr.edu.kutuphane.storage.FileStorage;

/** Ortak servisleri, gerçek FIFO/LIFO akışını ve uygulama kalıcılığını bağlar. */
public final class LibraryWorkspace implements AutoCloseable {
    public record WaitRequest(String bookId, String memberId) { }
    public final BookService books = new BookService();
    public final MemberService members = new MemberService();
    public final LoanService loans = new LoanService(books, members);
    private final QueueCustom<WaitRequest> waiting = new QueueCustom<>();
    private final StackCustom<String> history = new StackCustom<>();
    private final Path directory;
    private final FileStorage storage;
    private final FileChannel lockChannel;
    private final FileLock lock;

    public static Path defaultDirectory() {
        String override = System.getProperty("kutuphane.dataDir");
        if (override != null && !override.isBlank()) return Path.of(override).toAbsolutePath();
        String os = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT);
        if (os.contains("win")) {
            String local = System.getenv("LOCALAPPDATA");
            if (local != null && !local.isBlank()) return Path.of(local, "KutuphaneSistemi");
        }
        if (os.contains("mac")) return Path.of(System.getProperty("user.home"), "Library", "Application Support", "KutuphaneSistemi");
        return Path.of(System.getProperty("user.home"), ".local", "share", "KutuphaneSistemi");
    }

    public LibraryWorkspace(Path directory) throws IOException {
        this.directory = directory.toAbsolutePath();
        Files.createDirectories(this.directory);
        storage = new FileStorage(this.directory);
        lockChannel = FileChannel.open(this.directory.resolve("workspace.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            lock = lockChannel.tryLock();
            if (lock == null) throw new IOException("Veri klasörü başka bir uygulamada açık.");
        } catch (IOException | OverlappingFileLockException error) {
            lockChannel.close();
            throw new IOException("Veri klasörü kullanılıyor; diğer uygulamayı kapatın.", error);
        }
        try {
            storage.restoreAll(books, members, loans);
            if (!storage.getWarnings().isEmpty()) throw new IOException("Veri dosyalarında hatalı kayıt var. Yedekleri koruyarak dosyaları kontrol edin: " + this.directory);
            loadExtras();
        } catch (IOException | RuntimeException error) {
            close();
            throw error;
        }
    }

    public Path directory() { return directory; }
    public DynamicArray<String> warnings() { return storage.getWarnings(); }

    /** Kuyruk döndürülerek gezilir; FIFO sırası korunur. Hazır koleksiyon kullanılmaz. */
    public DynamicArray<WaitRequest> waiting() {
        DynamicArray<WaitRequest> result = new DynamicArray<>();
        int count = waiting.size();
        for (int i = 0; i < count; i++) {
            WaitRequest request = waiting.dequeue();
            result.add(request);
            waiting.enqueue(request);
        }
        return result;
    }

    /** Son işlem ilk gösterilir; görüntüleme gerçek yığını tüketmez. */
    public DynamicArray<String> history() {
        DynamicArray<String> result = new DynamicArray<>();
        StackCustom<String> temporary = new StackCustom<>();
        while (!history.isEmpty()) {
            String value = history.pop();
            result.add(value);
            temporary.push(value);
        }
        while (!temporary.isEmpty()) history.push(temporary.pop());
        return result;
    }

    public void changed(String description) throws IOException {
        history.push(LocalDateTime.now().withNano(0) + "  " + description);
        save();
    }

    public void save() throws IOException {
        storage.saveAll(books, members, loans);
        StringBuilder queueText = new StringBuilder();
        var requests = waiting();
        for (int i = 0; i < requests.size(); i++) {
            var request = requests.get(i);
            queueText.append(encode(request.bookId())).append('|').append(encode(request.memberId())).append('\n');
        }
        writeExtra("waiting.txt", queueText.toString());
        StringBuilder historyText = new StringBuilder();
        var entries = history();
        for (int i = 0; i < entries.size(); i++) historyText.append(encode(entries.get(i))).append('\n');
        writeExtra("history.txt", historyText.toString());
    }

    public void addMember(Member member) throws IOException { members.add(member); changed("Üye eklendi: " + member.id()); }
    public void updateMember(String id, String name, String email) throws IOException {
        members.update(id, name, email); changed("Üye güncellendi: " + id);
    }
    public void removeMember(String id) throws IOException {
        if (!loans.findByMemberId(id).isEmpty()) throw new IllegalArgumentException("İşlem geçmişi olan üye silinemez.");
        var requests = waiting();
        for (int i = 0; i < requests.size(); i++) if (requests.get(i).memberId().equals(id))
            throw new IllegalArgumentException("Kuyrukta bekleyen üye silinemez.");
        members.remove(id); changed("Üye silindi: " + id);
    }
    public void removeBook(String id) throws IOException {
        if (!loans.findByBookId(id).isEmpty()) throw new IllegalArgumentException("İşlem geçmişi olan kitap silinemez.");
        var requests = waiting();
        for (int i = 0; i < requests.size(); i++) if (requests.get(i).bookId().equals(id))
            throw new IllegalArgumentException("Bekleme talebi olan kitap silinemez.");
        books.remove(id); changed("Kitap silindi: " + id);
    }
    public Loan borrow(String bookId, String memberId, int days) throws IOException {
        WaitRequest first = firstWaiting(bookId);
        if (first != null && !first.memberId().equals(memberId))
            throw new IllegalArgumentException("Önce bu kitabın ilk bekleme talebini karşılayın.");
        Loan loan = loans.borrowBook(bookId, memberId, LocalDate.now(), days);
        if (first != null) removeWaiting(first);
        changed("Ödünç verildi: " + loan.id() + " / " + bookId + " / " + memberId);
        return loan;
    }
    public Loan returnLoan(String loanId) throws IOException {
        Loan loan = loans.returnBook(loanId);
        changed("İade alındı: " + loan.id());
        return loan;
    }
    public void enqueue(String bookId, String memberId) throws IOException {
        Book book = books.findById(bookId);
        Member member = members.findById(memberId);
        if (book == null || member == null) throw new IllegalArgumentException("Kayıtlı kitap ve üye seçin.");
        if (book.availableStock() > 0) throw new IllegalArgumentException("Kitap stokta; doğrudan ödünç verilebilir.");
        if (loans.hasActiveLoan(book.id(), member.id())) throw new IllegalArgumentException("Bu üyenin kitap için aktif ödüncü var.");
        WaitRequest request = new WaitRequest(book.id(), member.id());
        var requests = waiting();
        for (int i = 0; i < requests.size(); i++) if (requests.get(i).equals(request))
            throw new IllegalArgumentException("Aynı bekleme talebi zaten var.");
        waiting.enqueue(request);
        changed("Kuyruğa eklendi: " + book.id() + " / " + member.id());
    }
    public void cancelWaiting(WaitRequest request) throws IOException {
        removeWaiting(request); changed("Bekleme talebi iptal edildi: " + request.memberId());
    }
    /** Kitap başına ilk talep karşılanır; farklı kitapların talepleri birbirini engellemez. */
    public Loan fulfillWaiting(WaitRequest request) throws IOException {
        if (!request.equals(firstWaiting(request.bookId()))) throw new IllegalArgumentException("Bu kitap için önce sıranın başındaki talebi seçin.");
        return borrow(request.bookId(), request.memberId(), LoanService.DEFAULT_LOAN_DAYS);
    }
    private WaitRequest firstWaiting(String bookId) {
        var requests = waiting();
        for (int i = 0; i < requests.size(); i++) if (requests.get(i).bookId().equals(bookId)) return requests.get(i);
        return null;
    }
    private void removeWaiting(WaitRequest target) {
        boolean found = false;
        int count = waiting.size();
        for (int i = 0; i < count; i++) {
            var request = waiting.dequeue();
            if (!found && request.equals(target)) found = true;
            else waiting.enqueue(request);
        }
        if (!found) throw new IllegalArgumentException("Bekleme talebi bulunamadı.");
    }
    private static String encode(String text) { return Base64.getEncoder().encodeToString(text.getBytes(StandardCharsets.UTF_8)); }
    private static String decode(String text) { return new String(Base64.getDecoder().decode(text), StandardCharsets.UTF_8); }
    private void writeExtra(String name, String text) throws IOException {
        Path temporary = Files.createTempFile(directory, name, ".tmp");
        try {
            Files.writeString(temporary, text, StandardCharsets.UTF_8);
            try { Files.move(temporary, directory.resolve(name), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE); }
            catch (AtomicMoveNotSupportedException unsupported) { Files.move(temporary, directory.resolve(name), StandardCopyOption.REPLACE_EXISTING); }
        } finally { Files.deleteIfExists(temporary); }
    }
    private void loadExtras() throws IOException {
        Path queueFile = directory.resolve("waiting.txt");
        if (Files.exists(queueFile)) try (var reader = Files.newBufferedReader(queueFile, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] fields = line.split("\\|", -1);
                if (fields.length != 2) throw new IOException("Bekleme dosyası bozuk; asıl dosyayı koruyup kontrol edin.");
                WaitRequest request = new WaitRequest(decode(fields[0]), decode(fields[1]));
                if (books.findById(request.bookId()) == null || members.findById(request.memberId()) == null)
                    throw new IOException("Bekleme talebinin kitap/üye kaydı bulunamadı.");
                waiting.enqueue(request);
            }
        }
        Path historyFile = directory.resolve("history.txt");
        if (Files.exists(historyFile)) try (var reader = Files.newBufferedReader(historyFile, StandardCharsets.UTF_8)) {
            StackCustom<String> reverse = new StackCustom<>();
            String line;
            while ((line = reader.readLine()) != null) if (!line.isBlank()) reverse.push(decode(line));
            while (!reverse.isEmpty()) history.push(reverse.pop());
        }
    }
    @Override public void close() throws IOException { lock.release(); lockChannel.close(); }
}
