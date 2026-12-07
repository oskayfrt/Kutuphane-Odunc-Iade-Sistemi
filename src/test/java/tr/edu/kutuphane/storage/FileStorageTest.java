package tr.edu.kutuphane.storage;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.datastructures.LinkedListCustom;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.model.Loan;
import tr.edu.kutuphane.model.Member;
import tr.edu.kutuphane.service.BookService;
import tr.edu.kutuphane.service.LoanService;
import tr.edu.kutuphane.service.MemberService;

class FileStorageTest {
    @TempDir
    Path tempDir;

    private FileStorage storage;

    @BeforeEach
    void setUp() {
        storage = new FileStorage(tempDir.resolve("data"));
    }

    private static Book book(String id, String isbn) {
        return new Book(id, "Başlık " + id, "Yazar " + id, isbn, 3, 3);
    }

    // 1. İlk çalıştırmada dosya oluşturma
    @Test
    void firstRunCreatesFilesAndReturnsEmptyLists() throws IOException {
        assertFalse(Files.exists(tempDir.resolve("data")));

        assertTrue(storage.loadBooks().isEmpty());
        assertTrue(storage.loadMembers().isEmpty());
        assertTrue(storage.loadLoans().isEmpty());

        assertTrue(Files.exists(storage.getBooksPath()));
        assertTrue(Files.exists(storage.getMembersPath()));
        assertTrue(Files.exists(storage.getLoansPath()));
    }

    // 2. Tek kayıt kaydetme ve okuma
    @Test
    void saveAndLoadSingleBook() throws IOException {
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(book("B1", "9780132350884"));
        storage.saveBooks(books);

        DynamicArray<Book> loaded = storage.loadBooks();
        assertEquals(1, loaded.size());
        assertEquals(books.get(0), loaded.get(0));
        assertEquals(0, storage.getWarnings().size());
    }

    // 3. Birden fazla kayıt kaydetme
    @Test
    void saveAndLoadMultipleRecordsOfAllTypes() throws IOException {
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(book("B1", "9780132350884"));
        books.add(book("B2", "9780134685991"));
        books.add(new Book("B3", "Kısmen Ödünçte", "Ali Veli", "0306406152", 5, 2));
        storage.saveBooks(books);

        DynamicArray<Member> members = new DynamicArray<>();
        members.add(new Member("M1", "Ayşe Yılmaz", "ayse@example.com"));
        members.add(new Member("M2", "Mehmet Demir", "mehmet@example.com"));
        storage.saveMembers(members);

        LinkedListCustom<Loan> loans = new LinkedListCustom<>();
        loans.addLast(new Loan("L1", "B1", "M1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15), null));
        loans.addLast(new Loan("L2", "B2", "M2", LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 16),
                LocalDate.of(2026, 3, 10)));
        storage.saveLoans(loans);

        DynamicArray<Book> loadedBooks = storage.loadBooks();
        assertEquals(3, loadedBooks.size());
        for (int i = 0; i < 3; i++) assertEquals(books.get(i), loadedBooks.get(i));

        DynamicArray<Member> loadedMembers = storage.loadMembers();
        assertEquals(2, loadedMembers.size());
        assertEquals(members.get(1), loadedMembers.get(1));

        LinkedListCustom<Loan> loadedLoans = storage.loadLoans();
        assertEquals(2, loadedLoans.size());
        assertNull(loadedLoans.get(0).returnedDate());
        assertEquals(loans.get(1), loadedLoans.get(1));
    }

    // 4. Kayıt ekleme ve güncelleme
    @Test
    void appendAndUpdateBook() throws IOException {
        storage.appendBook(book("B1", "9780132350884"));
        storage.appendBook(book("B2", "9780134685991"));
        assertEquals(2, storage.loadBooks().size());

        Book changed = new Book("B2", "Yeni Başlık", "Yeni Yazar", "9780134685991", 4, 4);
        assertTrue(storage.updateBook(changed));

        DynamicArray<Book> loaded = storage.loadBooks();
        assertEquals(2, loaded.size());
        assertEquals(book("B1", "9780132350884"), loaded.get(0));
        assertEquals(changed, loaded.get(1));

        assertFalse(storage.updateBook(book("YOK", "9780306406157")));
    }

    // 5. Kayıt silme
    @Test
    void deleteBookAndMember() throws IOException {
        storage.appendBook(book("B1", "9780132350884"));
        storage.appendBook(book("B2", "9780134685991"));
        assertTrue(storage.deleteBook("B1"));
        assertFalse(storage.deleteBook("B1"));

        DynamicArray<Book> loaded = storage.loadBooks();
        assertEquals(1, loaded.size());
        assertEquals("B2", loaded.get(0).id());

        storage.appendMember(new Member("M1", "Ayşe Yılmaz", "ayse@example.com"));
        assertTrue(storage.deleteMember("M1"));
        assertTrue(storage.loadMembers().isEmpty());
    }

    @Test
    void saveEmptyListEmptiesTheFile() throws IOException {
        storage.appendBook(book("B1", "9780132350884"));
        storage.saveBooks(new DynamicArray<>());
        assertTrue(storage.loadBooks().isEmpty());
    }

    // 6. Boş dosya okuma
    @Test
    void emptyFileReturnsEmptyListWithoutWarnings() throws IOException {
        Files.createDirectories(tempDir.resolve("data"));
        Files.writeString(storage.getBooksPath(), "");
        Files.writeString(storage.getMembersPath(), "\n\n   \n");

        assertTrue(storage.loadBooks().isEmpty());
        assertTrue(storage.loadMembers().isEmpty());
        assertEquals(0, storage.getWarnings().size());
    }

    // 7. Hatalı kayıt okuma
    @Test
    void corruptedLinesAreSkippedWithWarnings() throws IOException {
        Files.createDirectories(tempDir.resolve("data"));
        String content = String.join("\n",
                "B1|Temiz Kod|Robert Martin|9780132350884|3|3",   // geçerli
                "bu satır tamamen anlamsız",                        // alan sayısı yanlış
                "B2|Eksik|Alan",                                    // eksik alan
                "B3|Sayı Hatası|Yazar|9780134685991|üç|1",          // sayı değil
                "B4|Stok Hatası|Yazar|9780306406157|2|5",           // mevcut > toplam
                "B5|ISBN Hatası|Yazar|123|1|1",                     // geçersiz ISBN
                "B6|Kaçış Hatası|Yazar|9780132350884|1|1\\",        // satır sonunda yalnız '\'
                "B7|Başka|Yazar|9780134685991|1|1") + "\n";         // geçerli
        Files.writeString(storage.getBooksPath(), content, StandardCharsets.UTF_8);

        DynamicArray<Book> loaded = storage.loadBooks();
        assertEquals(2, loaded.size());
        assertEquals("B1", loaded.get(0).id());
        assertEquals("B7", loaded.get(1).id());
        assertEquals(6, storage.getWarnings().size());
        assertTrue(storage.getWarnings().get(0).contains("satır 2"));
    }

    @Test
    void corruptedLoanLinesAreSkipped() throws IOException {
        Files.createDirectories(tempDir.resolve("data"));
        String content = String.join("\n",
                "L1|B1|M1|2026-03-01|2026-03-15|",
                "L2|B1|M1|01.03.2026|2026-03-15|",          // yanlış tarih biçimi
                "L3|B1|M1|2026-03-10|2026-03-01|",          // teslim tarihi ödünçten önce
                "L4|B1|M1|2026-03-01|2026-03-15|2026-02-01") + "\n"; // iade ödünçten önce
        Files.writeString(storage.getLoansPath(), content, StandardCharsets.UTF_8);

        LinkedListCustom<Loan> loaded = storage.loadLoans();
        assertEquals(1, loaded.size());
        assertEquals(3, storage.getWarnings().size());
    }

    // 8. Türkçe karakter testi
    @Test
    void turkishCharactersSurviveAndFileIsUtf8() throws IOException {
        Member member = new Member("M1", "Şükrü Çağlar İğdır", "sukru@example.com");
        Book turkish = new Book("B1", "Öğretmenin Işık Dolu Günleri", "Ömer Seyfettin", "9780132350884", 1, 1);
        DynamicArray<Member> members = new DynamicArray<>();
        members.add(member);
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(turkish);
        storage.saveMembers(members);
        storage.saveBooks(books);

        assertEquals(member, storage.loadMembers().get(0));
        assertEquals(turkish, storage.loadBooks().get(0));

        String raw = new String(Files.readAllBytes(storage.getMembersPath()), StandardCharsets.UTF_8);
        assertTrue(raw.contains("Şükrü Çağlar İğdır"));
    }

    @Test
    void separatorBackslashAndNewlineInsideFieldsAreEscaped() throws IOException {
        Book tricky = new Book("B|1", "Ad | Soyad \\ Test\nİkinci satır", "Yazar", "9780132350884", 2, 1);
        DynamicArray<Book> books = new DynamicArray<>();
        books.add(tricky);
        storage.saveBooks(books);

        assertEquals(1, Files.readAllLines(storage.getBooksPath()).size()); // hâlâ tek satır
        assertEquals(tricky, storage.loadBooks().get(0));
    }

    @Test
    void utf8BomAtFileStartIsIgnored() throws IOException {
        Files.createDirectories(tempDir.resolve("data"));
        Files.writeString(storage.getMembersPath(),
                "\uFEFFM1|Ayşe Yılmaz|ayse@example.com\n", StandardCharsets.UTF_8);

        DynamicArray<Member> loaded = storage.loadMembers();
        assertEquals(1, loaded.size());
        assertEquals("M1", loaded.get(0).id());
    }

    // 9. Program kapatılıp açıldığında kayıtların korunması (yeni FileStorage = yeniden açılış)
    @Test
    void dataSurvivesRestartWithNewStorageObject() throws IOException {
        storage.appendBook(book("B1", "9780132350884"));
        storage.appendMember(new Member("M1", "Ayşe Yılmaz", "ayse@example.com"));

        FileStorage afterRestart = new FileStorage(tempDir.resolve("data"));
        assertEquals(1, afterRestart.loadBooks().size());
        assertEquals("Ayşe Yılmaz", afterRestart.loadMembers().get(0).fullName());
    }

    @Test
    void saveAllAndRestoreAllRebuildServicesWithConsistentStock() throws IOException {
        BookService books = new BookService();
        MemberService members = new MemberService();
        LoanService loans = new LoanService(books, members);
        books.add(new Book("B1", "Temiz Kod", "Robert Martin", "9780132350884", 2, 2));
        members.add(new Member("M1", "Ayşe Yılmaz", "ayse@example.com"));
        members.add(new Member("M2", "Mehmet Demir", "mehmet@example.com"));
        loans.borrowBook("L1", "B1", "M1", LocalDate.of(2026, 3, 1), LocalDate.of(2026, 3, 15));
        loans.borrowBook("L2", "B1", "M2", LocalDate.of(2026, 3, 2), LocalDate.of(2026, 3, 16));
        loans.returnBook("L2", LocalDate.of(2026, 3, 5));
        storage.saveAll(books, members, loans);

        BookService books2 = new BookService();
        MemberService members2 = new MemberService();
        LoanService loans2 = new LoanService(books2, members2);
        new FileStorage(tempDir.resolve("data")).restoreAll(books2, members2, loans2);

        assertEquals(1, books2.count());
        assertEquals(2, members2.count());
        assertEquals(2, loans2.count());
        assertEquals(1, books2.findById("B1").availableStock()); // L1 hâlâ ödünçte
        assertFalse(loans2.findById("L1").isReturned());
        assertTrue(loans2.findById("L2").isReturned());
    }

    // IOException yönetimi
    @Test
    void ioProblemsAreReportedAsIOException() throws IOException {
        Path blocker = tempDir.resolve("blocker");
        Files.writeString(blocker, "bu bir klasör değil");
        FileStorage broken = new FileStorage(blocker.resolve("data"));

        assertThrows(IOException.class, broken::loadBooks);
        assertThrows(IOException.class, () -> broken.saveBooks(new DynamicArray<>()));
    }

    @Test
    void invalidUtf8BytesAreReportedAsIOException() throws IOException {
        Files.createDirectories(tempDir.resolve("data"));
        Files.write(storage.getBooksPath(), new byte[] {(byte) 0xFF, (byte) 0xFE, (byte) 0xFD, '\n'});
        assertThrows(IOException.class, storage::loadBooks);
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> storage.saveBooks(null));
        assertThrows(NullPointerException.class, () -> new FileStorage(null));
    }
}