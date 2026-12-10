package tr.edu.kutuphane.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tr.edu.kutuphane.datastructures.LinkedListCustom;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.model.Loan;
import tr.edu.kutuphane.model.Member;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class LoanServiceTest {

    private BookService bookService;
    private MemberService memberService;
    private LoanService loanService;

    @BeforeEach
    void setUp() {
        bookService = new BookService();
        memberService = new MemberService();
        loanService = new LoanService(bookService, memberService);

        bookService.add(new Book("B1", "Veri Yapıları", "Yazar A", "9781234567890", 2, 2));
        bookService.add(new Book("B2", "Algoritmalar", "Yazar B", "9780987654321", 1, 1));
        memberService.add(new Member("M1", "Örnek Üye Bir", "m1@example.invalid"));
        memberService.add(new Member("M2", "Örnek Üye İki", "m2@example.invalid"));
    }

    @Test
    void borrowingWithEmptyMemberStoreMustNotChangeStockOrHistory() {
        LoanService service = new LoanService(bookService, new MemberService());
        assertThrows(IllegalArgumentException.class, () ->
                service.borrowBook("B1", "MISSING"));
        assertEquals(0, service.count());
        assertEquals(2, bookService.findById("B1").availableStock());
    }

    @Test
    void borrowingWithUnknownMemberMustNotChangeExistingLoansOrStock() {
        loanService.borrowBook("B1", "M1");
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("B1", "MISSING"));
        assertEquals(1, loanService.count());
        assertEquals(1, bookService.findById("B1").availableStock());
        assertEquals(1, loanService.findByMemberId("M1").size());
        assertTrue(loanService.findByMemberId("MISSING").isEmpty());
    }

    @Test
    void borrowBookShouldDecreaseAvailableStockAndRecordHistory() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        LocalDate dueDate = LocalDate.of(2026, 10, 15);

        Loan loan = loanService.borrowBook("L1", "B1", "M1", borrowDate, dueDate);

        assertNotNull(loan);
        assertEquals(1, loanService.count());
        assertFalse(loan.isReturned());
        assertEquals(1, bookService.findById("B1").availableStock());
    }

    @Test
    void borrowBookShouldFailWhenStockIsZeroOrDuplicateActiveLoan() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        LocalDate dueDate = LocalDate.of(2026, 10, 15);

        loanService.borrowBook("L1", "B2", "M1", borrowDate, dueDate);

        // Aynı üye aynı kitabı iade etmeden tekrar alamaz
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("L2", "B2", "M1", borrowDate, dueDate));

        // Stok 0 olduğunda başka üye de ödünç alamaz
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("L3", "B2", "M2", borrowDate, dueDate));
    }

    @Test
    void returnBookShouldMarkReturnedAndIncreaseAvailableStock() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        LocalDate dueDate = LocalDate.of(2026, 10, 15);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, dueDate);

        Loan returned = loanService.returnBook("L1", LocalDate.of(2026, 10, 10));

        assertTrue(returned.isReturned());
        assertEquals(LocalDate.of(2026, 10, 10), returned.returnedDate());
        assertEquals(2, bookService.findById("B1").availableStock());
        assertEquals(0, loanService.findActiveLoans().size());
        assertEquals(1, loanService.findReturnedLoans().size());
    }

    @Test
    void findOverdueLoansShouldDetectLateBooksAndCalculateDays() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        LocalDate dueDate = LocalDate.of(2026, 10, 15);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, dueDate);
        loanService.borrowBook("L2", "B2", "M2", borrowDate, LocalDate.of(2026, 10, 25));

        LocalDate checkDate = LocalDate.of(2026, 10, 20);
        LinkedListCustom<Loan> overdueList = loanService.findOverdueLoans(checkDate);

        assertEquals(1, overdueList.size());
        Loan overdueLoan = overdueList.get(0);
        assertEquals("L1", overdueLoan.id());
        assertEquals(5, overdueLoan.overdueDays(checkDate));
    }

    @Test
    void borrowBookWithAutoIdAndInvalidInputsShouldValidateProperly() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);

        Loan autoLoan = loanService.borrowBook("B1", "M1", borrowDate, 7);
        assertTrue(autoLoan.id().startsWith("L-"));
        assertEquals(1, loanService.activeLoanCount());

        // Geçersiz ödünç süresi
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("B2", "M2", borrowDate, 0));

        // Son teslim tarihi ödünç tarihinden önce olamaz
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("L99", "B2", "M2", borrowDate, borrowDate.minusDays(1)));

        // Aynı işlem ID tekrar kullanılamaz
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook(autoLoan.id(), "B2", "M2", borrowDate, borrowDate.plusDays(10)));

        // Olmayan kitap ödünç verilemez
        assertThrows(IllegalArgumentException.class, () ->
                loanService.borrowBook("L100", "B999", "M2", borrowDate, borrowDate.plusDays(10)));
    }

    @Test
    void returnBookByBookAndMemberAndErrorCasesShouldBeHandled() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        LocalDate dueDate = LocalDate.of(2026, 10, 15);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, dueDate);

        // İade tarihi ödünç tarihinden önce olamaz
        assertThrows(IllegalArgumentException.class, () ->
                loanService.returnBook("L1", LocalDate.of(2026, 9, 30)));

        // Kitap ve üye ID üzerinden iade
        Loan returned = loanService.returnBookByBookAndMember("B1", "M1", LocalDate.of(2026, 10, 10));
        assertTrue(returned.isReturned());
        assertEquals("L1", returned.id());

        // Zaten iade edilmiş kayıt tekrar iade edilemez
        assertThrows(IllegalArgumentException.class, () ->
                loanService.returnBook("L1", LocalDate.of(2026, 10, 11)));

        // Aktif kayıt kalmadığı için kitap+üye ile iade hata vermeli
        assertThrows(IllegalArgumentException.class, () ->
                loanService.returnBookByBookAndMember("B1", "M1", LocalDate.of(2026, 10, 12)));

        // Kayıtsız işlem ID hata vermeli
        assertThrows(IllegalArgumentException.class, () ->
                loanService.returnBook("L999", LocalDate.of(2026, 10, 12)));
    }

    @Test
    void countAndMemberQueryMethodsShouldEvaluateAccurately() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, LocalDate.of(2026, 10, 15));
        loanService.borrowBook("L2", "B2", "M1", borrowDate, LocalDate.of(2026, 10, 25));
        loanService.borrowBook("L3", "B1", "M2", borrowDate, LocalDate.of(2026, 10, 20));
        loanService.returnBook("L2", LocalDate.of(2026, 10, 10));

        LocalDate checkDate = LocalDate.of(2026, 10, 18);

        assertEquals(3, loanService.count());
        assertEquals(2, loanService.activeLoanCount());
        assertEquals(1, loanService.returnedLoanCount());
        assertEquals(1, loanService.overdueLoanCount(checkDate));
        assertEquals(1, loanService.activeLoanCountForMember("M1"));

        assertTrue(loanService.hasActiveLoan("B1", "M1"));
        assertFalse(loanService.hasActiveLoan("B2", "M1"));
        assertTrue(loanService.hasOverdueLoansForMember("M1", checkDate));
        assertFalse(loanService.hasOverdueLoansForMember("M2", checkDate));

        assertEquals(1, loanService.findActiveLoansByMemberId("M1").size());
        assertEquals(2, loanService.findByMemberId("M1").size());
        assertEquals(2, loanService.findByBookId("B1").size());
    }

    @Test
    void findRecentLoansFirstAndFindByKeywordShouldReturnExpectedResults() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, LocalDate.of(2026, 10, 15));
        loanService.borrowBook("L2", "B2", "M2", borrowDate, LocalDate.of(2026, 10, 20));

        LinkedListCustom<Loan> recent = loanService.findRecentLoansFirst();
        assertEquals(2, recent.size());
        assertEquals("L2", recent.get(0).id());
        assertEquals("L1", recent.get(1).id());

        // Ana liste sırasının bozulmadığını doğrula
        assertEquals("L1", loanService.findAll().get(0).id());

        // Büyük/küçük harf duyarsız arama
        LinkedListCustom<Loan> searchResult = loanService.findByKeyword("m2");
        assertEquals(1, searchResult.size());
        assertEquals("L2", searchResult.get(0).id());
        assertEquals(2, loanService.findByKeyword("   ").size());
    }

    @Test
    void calculateOverdueFeeShouldComputeCorrectAmountAndValidateInputs() {
        LocalDate borrowDate = LocalDate.of(2026, 10, 1);
        loanService.borrowBook("L1", "B1", "M1", borrowDate, LocalDate.of(2026, 10, 15));

        LocalDate checkDate = LocalDate.of(2026, 10, 20); // 5 gün gecikme
        assertEquals(15.0, loanService.calculateOverdueFee("L1", checkDate, 3.0), 0.001);
        assertEquals(5 * LoanService.DEFAULT_DAILY_OVERDUE_FEE,
                loanService.calculateOverdueFee("L1", checkDate), 0.001);

        // Teslim tarihi geçmemişse ücret 0 olmalı
        assertEquals(0.0, loanService.calculateOverdueFee("L1", LocalDate.of(2026, 10, 10), 3.0), 0.001);

        // Negatif günlük ücret veya olmayan kayıt hata vermeli
        assertThrows(IllegalArgumentException.class, () ->
                loanService.calculateOverdueFee("L1", checkDate, -1.0));
        assertThrows(IllegalArgumentException.class, () ->
                loanService.calculateOverdueFee("L999", checkDate, 3.0));

        // İade edildikten sonra aktif gecikme ücreti 0 olmalı
        loanService.returnBook("L1", LocalDate.of(2026, 10, 12));
        assertEquals(0.0, loanService.calculateOverdueFee("L1", checkDate, 3.0), 0.001);
    }
}
