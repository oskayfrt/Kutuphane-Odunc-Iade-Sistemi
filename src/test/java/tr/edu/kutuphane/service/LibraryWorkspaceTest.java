package tr.edu.kutuphane.service;

import java.io.IOException;
import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import tr.edu.kutuphane.model.*;
import static org.junit.jupiter.api.Assertions.*;

class LibraryWorkspaceTest {
    @TempDir Path directory;

    private void seed(LibraryWorkspace work) throws IOException {
        work.books.add(new Book("B1", "Örnek | Kitap", "Yaşar Kemal", "9780132350884", 1, 1));
        work.addMember(new Member("M1", "Örnek Bir", "m1@example.invalid"));
        work.addMember(new Member("M2", "Örnek İki", "m2@example.invalid"));
        work.addMember(new Member("M3", "Örnek Üç", "m3@example.invalid"));
        work.changed("Kitap eklendi");
    }

    @Test void restartRestoresStockLoansQueueAndLifoHistory() throws IOException {
        String loanId;
        String newest;
        try (var work = new LibraryWorkspace(directory)) {
            seed(work);
            loanId = work.borrow("B1", "M1", 14).id();
            work.enqueue("B1", "M2");
            work.enqueue("B1", "M3");
            newest = work.history().get(0);
        }
        try (var work = new LibraryWorkspace(directory)) {
            assertEquals("Örnek | Kitap", work.books.findById("B1").title());
            assertEquals(0, work.books.findById("B1").availableStock());
            assertEquals(1, work.loans.count());
            assertEquals(2, work.waiting().size());
            assertEquals("M2", work.waiting().get(0).memberId());
            assertEquals("M3", work.waiting().get(1).memberId());
            assertEquals(newest, work.history().get(0));
            work.returnLoan(loanId);
            Loan next = work.fulfillWaiting(work.waiting().get(0));
            assertEquals("M2", next.memberId());
            assertEquals("M3", work.waiting().get(0).memberId());
        }
    }

    @Test void fifoCannotBeBypassedOrDuplicated() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work);
            var loan = work.borrow("B1", "M1", 7);
            work.enqueue("B1", "M2"); work.enqueue("B1", "M3");
            assertThrows(IllegalArgumentException.class, () -> work.enqueue("B1", "M2"));
            work.returnLoan(loan.id());
            assertThrows(IllegalArgumentException.class, () -> work.fulfillWaiting(work.waiting().get(1)));
            assertThrows(IllegalArgumentException.class, () -> work.borrow("B1", "M3", 7));
            assertEquals(1, work.books.findById("B1").availableStock());
            assertEquals(2, work.waiting().size());
        }
    }

    @Test void queueCancellationPreservesRemainingOrder() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work); work.borrow("B1", "M1", 7);
            work.enqueue("B1", "M2"); work.enqueue("B1", "M3");
            work.cancelWaiting(work.waiting().get(0));
            assertEquals(1, work.waiting().size());
            assertEquals("M3", work.waiting().get(0).memberId());
        }
    }

    @Test void historyAndQueueViewsDoNotConsumeTheirStructures() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work); work.borrow("B1", "M1", 7); work.enqueue("B1", "M2");
            int count = work.history().size(); String top = work.history().get(0);
            for (int i = 0; i < 5; i++) { assertEquals(top, work.history().get(0)); assertEquals(1, work.waiting().size()); }
            assertEquals(count, work.history().size());
        }
    }

    @Test void historyReferencesCannotBeDeletedAndLostOnRestart() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work); var loan = work.borrow("B1", "M1", 7); work.returnLoan(loan.id());
            assertThrows(IllegalArgumentException.class, () -> work.removeBook("B1"));
            assertThrows(IllegalArgumentException.class, () -> work.removeMember("M1"));
        }
        try (var work = new LibraryWorkspace(directory)) { assertEquals(1, work.loans.findReturnedLoans().size()); }
    }

    @Test void secondApplicationCannotOverwriteTheSameData() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work);
            assertThrows(IOException.class, () -> new LibraryWorkspace(directory));
        }
        try (var work = new LibraryWorkspace(directory)) { assertEquals(3, work.members.count()); }
    }

    @Test void missingMemberCannotBorrowAndNoMutationOccurs() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            work.books.add(new Book("B1", "Kitap", "Yazar", "9780132350884"));
            assertThrows(IllegalArgumentException.class, () -> work.borrow("B1", "YOK", 14));
            assertEquals(1, work.books.findById("B1").availableStock());
            assertEquals(0, work.loans.count());
        }
    }

    @Test void corruptBusinessDataIsNotSilentlyOverwritten() throws IOException {
        Path file = directory.resolve("members.txt");
        Files.writeString(file, "bozuk kayit\n");
        assertThrows(IOException.class, () -> new LibraryWorkspace(directory));
        assertEquals("bozuk kayit\n", Files.readString(file));
    }

    @Test void availableBookAndActiveBorrowerCannotEnterQueue() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            seed(work);
            assertThrows(IllegalArgumentException.class, () -> work.enqueue("B1", "M2"));
            work.borrow("B1", "M1", 7);
            assertThrows(IllegalArgumentException.class, () -> work.enqueue("B1", "M1"));
            assertThrows(IllegalArgumentException.class, () -> work.enqueue("B1", "YOK"));
            assertTrue(work.waiting().isEmpty());
        }
    }

    @Test void saveFailureIsReportedInsteadOfClaimingSuccess() throws IOException {
        try (var work = new LibraryWorkspace(directory)) {
            Files.createDirectory(directory.resolve("history.txt"));
            assertThrows(IOException.class, () -> work.changed("Disk hatası denemesi"));
        }
    }
}
