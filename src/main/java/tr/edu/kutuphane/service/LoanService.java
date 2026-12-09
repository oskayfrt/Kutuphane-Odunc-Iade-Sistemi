package tr.edu.kutuphane.service;

import tr.edu.kutuphane.datastructures.LinkedListCustom;
import tr.edu.kutuphane.model.Book;
import tr.edu.kutuphane.model.Loan;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Objects;

/**
 * 3. kişi: Kitap ödünç alma, iade, gecikme takibi ve işlem geçmişi servisi.
 * Kitap ve üye servislerinin paylaşılan örneklerini kullanır.
 */
public class LoanService {
    public static final int DEFAULT_LOAN_DAYS = 14;
    public static final double DEFAULT_DAILY_OVERDUE_FEE = 2.5;

    private final BookService bookService;
    private final MemberService memberService;
    private final LinkedListCustom<Loan> loans = new LinkedListCustom<>();
    private int nextSequence = 1;

    public LoanService(BookService bookService, MemberService memberService) {
        this.bookService = Objects.requireNonNull(bookService, "BookService gerekli.");
        this.memberService = Objects.requireNonNull(memberService, "MemberService gerekli.");
    }

    /**
     * Toplam ödünç/iade kayıt sayısını döndürür. Zaman karmaşıklığı: O(1).
     */
    public int count() {
        return loans.size();
    }

    /**
     * Henüz iade edilmemiş aktif ödünç kayıtlarının sayısını ek liste oluşturmadan hesaplar.
     * Zaman karmaşıklığı: O(n), Ek alan: O(1).
     */
    public int activeLoanCount() {
        return loans.count(l -> !l.isReturned());
    }

    /**
     * İade edilmiş kayıtların sayısını ek liste oluşturmadan hesaplar.
     * Zaman karmaşıklığı: O(n), Ek alan: O(1).
     */
    public int returnedLoanCount() {
        return loans.count(Loan::isReturned);
    }

    /**
     * Bugünün tarihine göre geciken aktif ödünç sayısını döndürür.
     */
    public int overdueLoanCount() {
        return overdueLoanCount(LocalDate.now());
    }

    /**
     * Verilen referans tarihe göre geciken aktif ödünç sayısını hesaplar.
     * Zaman karmaşıklığı: O(n), Ek alan: O(1).
     */
    public int overdueLoanCount(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "Kontrol tarihi gerekli.");
        return loans.count(l -> !l.isReturned() && l.isOverdue(referenceDate));
    }

    /**
     * Belirli bir üyenin üzerinde bulunan aktif ödünç sayısını döndürür.
     */
    public int activeLoanCountForMember(String memberId) {
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        return loans.count(l -> !l.isReturned() && l.memberId().equals(cleanMemberId));
    }

    public BookService getBookService() {
        return bookService;
    }

    public MemberService getMemberService() {
        return memberService;
    }

    /**
     * Bugünün tarihi ve varsayılan ödünç süresi (14 gün) ile kitap ödünç verir.
     */
    public Loan borrowBook(String bookId, String memberId) {
        LocalDate today = LocalDate.now();
        return borrowBook(bookId, memberId, today, today.plusDays(DEFAULT_LOAN_DAYS));
    }

    /**
     * Belirtilen ödünç tarihi ve gün sayısı ile kitap ödünç verir.
     */
    public Loan borrowBook(String bookId, String memberId, LocalDate borrowedDate, int loanDays) {
        Objects.requireNonNull(borrowedDate, "Ödünç alma tarihi gerekli.");
        if (loanDays <= 0) {
            throw new IllegalArgumentException("Ödünç süresi en az 1 gün olmalıdır.");
        }
        return borrowBook(bookId, memberId, borrowedDate, borrowedDate.plusDays(loanDays));
    }

    /**
     * Otomatik işlem kimliği (ID) üreterek kitap ödünç verir.
     */
    public Loan borrowBook(String bookId, String memberId, LocalDate borrowedDate, LocalDate dueDate) {
        String generatedId = generateLoanId();
        return borrowBook(generatedId, bookId, memberId, borrowedDate, dueDate);
    }

    /**
     * Üye/kitap varlığını ve kitabın stok uygunluğunu denetleyerek ödünç verir.
     */
    public Loan borrowBook(String loanId, String bookId, String memberId, LocalDate borrowedDate, LocalDate dueDate) {
        String cleanLoanId = requireText(loanId, "Ödünç işlem kimliği gerekli.");
        String cleanBookId = requireText(bookId, "Kitap kimliği gerekli.");
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        Objects.requireNonNull(borrowedDate, "Ödünç alma tarihi gerekli.");
        Objects.requireNonNull(dueDate, "Son teslim tarihi gerekli.");

        if (dueDate.isBefore(borrowedDate)) {
            throw new IllegalArgumentException("Son teslim tarihi ödünç alma tarihinden önce olamaz.");
        }

        if (findById(cleanLoanId) != null) {
            throw new IllegalArgumentException("Bu ödünç işlem kimliği zaten kayıtlı: " + cleanLoanId);
        }

        // 1. Üye varlığını kontrol et (MemberService tamamlandığında otomatik denetler)
        validateMemberExists(cleanMemberId);

        // 2. Kitap varlığını kontrol et
        Book book = bookService.findById(cleanBookId);
        if (book == null) {
            throw new IllegalArgumentException("Kitap bulunamadı.");
        }

        // 3. Aynı üyenin aynı kitabı henüz iade etmeden tekrar almasını engelle
        if (hasActiveLoan(book.id(), cleanMemberId)) {
            throw new IllegalArgumentException("Bu üye aynı kitabı zaten ödünç almış ve henüz iade etmemiş.");
        }

        // 4. Kitap stok kontrolü ve stoktan 1 düşme (BookService entegrasyonu)
        bookService.borrowCopy(book.id());

        // 5. Yeni Loan kaydını oluştur ve özel bağlı listeye (LinkedListCustom) ekle
        Loan newLoan = new Loan(cleanLoanId, book.id(), cleanMemberId, borrowedDate, dueDate, null);
        loans.addLast(newLoan);
        return newLoan;
    }

    /**
     * Belirtilen üyenin ilgili kitap için iade edilmemiş aktif bir ödünç kaydı olup olmadığını kontrol eder.
     */
    public boolean hasActiveLoan(String bookId, String memberId) {
        String cleanBookId = requireText(bookId, "Kitap kimliği gerekli.");
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        return loans.anyMatch(l ->
                !l.isReturned()
                        && l.bookId().equals(cleanBookId)
                        && l.memberId().equals(cleanMemberId));
    }

    /**
     * Belirli bir üyenin verilen referans tarihte gecikmiş aktif kitabı olup olmadığını kontrol eder.
     */
    public boolean hasOverdueLoansForMember(String memberId, LocalDate referenceDate) {
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        Objects.requireNonNull(referenceDate, "Kontrol tarihi gerekli.");
        return loans.anyMatch(l ->
                !l.isReturned()
                        && l.memberId().equals(cleanMemberId)
                        && l.isOverdue(referenceDate));
    }

    /**
     * Bugünün tarihiyle ödünç kaydını iade alır.
     */
    public Loan returnBook(String loanId) {
        return returnBook(loanId, LocalDate.now());
    }

    /**
     * İşlem kimliği (loanId) ve iade tarihi ile kitabı iade alır, kitap stokunu 1 artırır.
     */
    public Loan returnBook(String loanId, LocalDate returnedDate) {
        String cleanLoanId = requireText(loanId, "Ödünç işlem kimliği gerekli.");
        Objects.requireNonNull(returnedDate, "İade tarihi gerekli.");

        Loan existing = findById(cleanLoanId);
        if (existing == null) {
            throw new IllegalArgumentException("Ödünç kaydı bulunamadı.");
        }
        if (existing.isReturned()) {
            throw new IllegalArgumentException("Bu kitap zaten iade edilmiş.");
        }
        if (returnedDate.isBefore(existing.borrowedDate())) {
            throw new IllegalArgumentException("İade tarihi ödünç alma tarihinden önce olamaz.");
        }

        // Record değişmez (immutable) olduğu için yeni iade tarihli kayıt oluşturulur
        Loan updatedLoan = existing.withReturnedDate(returnedDate);
        loans.replaceFirst(l -> l.id().equals(cleanLoanId), updatedLoan);

        // Kitap servisinde mevcut stoku 1 artır
        bookService.returnCopy(existing.bookId());

        return updatedLoan;
    }

    /**
     * Kitap kimliği ve üye kimliği üzerinden aktif ödünç kaydını bulup iade alır.
     */
    public Loan returnBookByBookAndMember(String bookId, String memberId, LocalDate returnedDate) {
        String cleanBookId = requireText(bookId, "Kitap kimliği gerekli.");
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");

        Loan activeLoan = loans.find(l ->
                !l.isReturned()
                        && l.bookId().equals(cleanBookId)
                        && l.memberId().equals(cleanMemberId));
        if (activeLoan == null) {
            throw new IllegalArgumentException("Bu üye ve kitap için aktif ödünç kaydı bulunamadı.");
        }
        return returnBook(activeLoan.id(), returnedDate);
    }

    /**
     * İşlem kimliğine (ID) göre ödünç kaydını bulur, yoksa null döner.
     */
    public Loan findById(String loanId) {
        if (loanId == null) {
            return null;
        }
        String clean = loanId.strip();
        return loans.find(l -> l.id().equals(clean));
    }

    /**
     * Tüm ödünç ve iade geçmişini (bağlı liste kopyası olarak) döndürür.
     */
    public LinkedListCustom<Loan> findAll() {
        return loans.filter(l -> true);
    }

    /**
     * Tüm ödünç ve iade geçmişini en yeniden eskiye sıralı yeni bir bağlı liste olarak döndürür.
     * Ana liste sırasını bozmaz; kopya üzerinde yerinde ters çevirme (reverse) uygular.
     */
    public LinkedListCustom<Loan> findRecentLoansFirst() {
        LinkedListCustom<Loan> copy = findAll();
        copy.reverse();
        return copy;
    }

    /**
     * Henüz iade edilmemiş (aktif) ödünç kayıtlarını döndürür.
     */
    public LinkedListCustom<Loan> findActiveLoans() {
        return loans.filter(l -> !l.isReturned());
    }

    /**
     * İade edilmiş geçmiş kayıtları döndürür.
     */
    public LinkedListCustom<Loan> findReturnedLoans() {
        return loans.filter(Loan::isReturned);
    }

    /**
     * Bugünün tarihine göre geciken (teslim tarihi geçmiş ve iade edilmemiş) kitapları belirler.
     */
    public LinkedListCustom<Loan> findOverdueLoans() {
        return findOverdueLoans(LocalDate.now());
    }

    /**
     * Verilen referans tarihe göre geciken (henüz iade edilmemiş ve son teslim tarihi geçmiş) kitapları belirler.
     */
    public LinkedListCustom<Loan> findOverdueLoans(LocalDate referenceDate) {
        Objects.requireNonNull(referenceDate, "Kontrol tarihi gerekli.");
        return loans.filter(l -> !l.isReturned() && l.isOverdue(referenceDate));
    }

    /**
     * Belirli bir üyenin tüm ödünç/iade geçmişini döndürür.
     */
    public LinkedListCustom<Loan> findByMemberId(String memberId) {
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        return loans.filter(l -> l.memberId().equals(cleanMemberId));
    }

    /**
     * Belirli bir üyenin henüz iade etmediği aktif ödünç kayıtlarını döndürür.
     */
    public LinkedListCustom<Loan> findActiveLoansByMemberId(String memberId) {
        String cleanMemberId = requireText(memberId, "Üye kimliği gerekli.");
        return loans.filter(l -> !l.isReturned() && l.memberId().equals(cleanMemberId));
    }

    /**
     * Belirli bir kitabın tüm ödünç/iade geçmişini döndürür.
     */
    public LinkedListCustom<Loan> findByBookId(String bookId) {
        String cleanBookId = requireText(bookId, "Kitap kimliği gerekli.");
        return loans.filter(l -> l.bookId().equals(cleanBookId));
    }

    /**
     * İşlem ID, kitap ID veya üye ID alanlarında büyük/küçük harf duyarsız arama yapar.
     */
    public LinkedListCustom<Loan> findByKeyword(String keyword) {
        if (keyword == null || keyword.strip().isEmpty()) {
            return findAll();
        }
        String query = keyword.strip().toLowerCase(Locale.ROOT);
        return loans.filter(l ->
                l.id().toLowerCase(Locale.ROOT).contains(query)
                        || l.bookId().toLowerCase(Locale.ROOT).contains(query)
                        || l.memberId().toLowerCase(Locale.ROOT).contains(query));
    }

    /**
     * Varsayılan günlük ücret üzerinden aktif bir ödünç kaydının gecikme ücretini hesaplar.
     */
    public double calculateOverdueFee(String loanId, LocalDate referenceDate) {
        return calculateOverdueFee(loanId, referenceDate, DEFAULT_DAILY_OVERDUE_FEE);
    }

    /**
     * Aktif (iade edilmemiş) bir ödünç kaydının verilen referans tarihteki gecikme ücretini hesaplar.
     * Kayıt iade edilmişse veya henüz gecikmemişse 0.0 döndürür.
     */
    public double calculateOverdueFee(String loanId, LocalDate referenceDate, double dailyFee) {
        String cleanLoanId = requireText(loanId, "Ödünç işlem kimliği gerekli.");
        Objects.requireNonNull(referenceDate, "Kontrol tarihi gerekli.");
        if (dailyFee < 0) {
            throw new IllegalArgumentException("Günlük gecikme ücreti negatif olamaz.");
        }

        Loan loan = findById(cleanLoanId);
        if (loan == null) {
            throw new IllegalArgumentException("Ödünç kaydı bulunamadı: " + cleanLoanId);
        }
        if (loan.isReturned() || !loan.isOverdue(referenceDate)) {
            return 0.0;
        }
        return loan.overdueDays(referenceDate) * dailyFee;
    }

    private String generateLoanId() {
        String candidate;
        do {
            candidate = "L-" + (nextSequence++);
        } while (findById(candidate) != null);
        return candidate;
    }

    private static String requireText(String value, String message) {
        if (value == null || value.strip().isEmpty()) {
            throw new IllegalArgumentException(message);
        }
        return value.strip();
    }

    /**
     * 2. kişi MemberService içerisine findById metodunu eklediğinde ve üye kaydı bulunduğunda
     * üyenin sistemde kayıtlı olup olmadığını denetler.
     */
    private void validateMemberExists(String memberId) {
        if (memberService.count() <= 0) {
            return;
        }
        try {
            Method findById = memberService.getClass().getMethod("findById", String.class);
            Object member = findById.invoke(memberService, memberId);
            if (member == null) {
                throw new IllegalArgumentException("Üye bulunamadı: " + memberId);
            }
        } catch (NoSuchMethodException ignored) {
            // MemberService.findById henüz 2. kişi tarafından eklenmemişse engelleme yapma
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception ignored) {
        }
    }
}