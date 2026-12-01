package tr.edu.kutuphane.algorithms;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;

class SortAlgorithmsTest {

    private DynamicArray<Book> books;

    @BeforeEach
    void setUp() {
        books = new DynamicArray<>();
        books.add(new Book("B3", "Veri Tabanlari", "Elmasri", "9780000000003"));
        books.add(new Book("B1", "Algoritmalar", "Cormen", "9780000000001"));
        books.add(new Book("B2", "Veri Yapilari", "Weiss", "9780000000002"));
    }

    /** Üç algoritmayı aynı girdiyle dener. */
    private void tumunuDene(int[] giris, int[] beklenen) {
        int[] a = giris.clone();
        SortAlgorithms.bubbleSort(a);
        assertArrayEquals(beklenen, a, "bubble");

        int[] b = giris.clone();
        SortAlgorithms.insertionSort(b);
        assertArrayEquals(beklenen, b, "insertion");

        int[] c = giris.clone();
        SortAlgorithms.mergeSort(c);
        assertArrayEquals(beklenen, c, "merge");
    }

    // ---------- int[] ----------

    @Test
    void siralanmamisDizi() {
        tumunuDene(new int[] {5, 3, 8, 1, 2}, new int[] {1, 2, 3, 5, 8});
    }

    @Test
    void zatenSiraliDizi() {
        tumunuDene(new int[] {1, 2, 3, 4, 5}, new int[] {1, 2, 3, 4, 5});
    }

    @Test
    void tersSiraliDizi() {
        tumunuDene(new int[] {5, 4, 3, 2, 1}, new int[] {1, 2, 3, 4, 5});
    }

    @Test
    void tekrarEdenElemanlar() {
        tumunuDene(new int[] {4, 2, 4, 1, 2}, new int[] {1, 2, 2, 4, 4});
    }

    @Test
    void negatifSayilar() {
        tumunuDene(new int[] {3, -1, 0, -7, 2}, new int[] {-7, -1, 0, 2, 3});
    }

    @Test
    void bosVeTekElemanliDizi() {
        tumunuDene(new int[0], new int[0]);
        tumunuDene(new int[] {9}, new int[] {9});
    }

    @Test
    void ciftVeTekUzunluk() {
        tumunuDene(new int[] {2, 1}, new int[] {1, 2});
        tumunuDene(new int[] {3, 1, 2}, new int[] {1, 2, 3});
    }

    @Test
    void nullDiziHataFirlatir() {
        assertThrows(IllegalArgumentException.class, () -> SortAlgorithms.bubbleSort((int[]) null));
        assertThrows(IllegalArgumentException.class, () -> SortAlgorithms.insertionSort((int[]) null));
        assertThrows(IllegalArgumentException.class, () -> SortAlgorithms.mergeSort((int[]) null));
    }

    // ---------- karşılaştırma sayıları (sayısal örnek {5,3,8,1,2}) ----------

    @Test
    void karsilastirmaSayilari() {
        int[] a = {5, 3, 8, 1, 2};
        SortAlgorithms.bubbleSort(a);
        assertEquals(10, SortAlgorithms.getLastComparisonCount());

        int[] b = {5, 3, 8, 1, 2};
        SortAlgorithms.insertionSort(b);
        assertEquals(9, SortAlgorithms.getLastComparisonCount());

        int[] c = {5, 3, 8, 1, 2};
        SortAlgorithms.mergeSort(c);
        assertEquals(6, SortAlgorithms.getLastComparisonCount());
    }

    @Test
    void zatenSiraliDizideBubbleVeInsertionEnIyiDurum() {
        int[] a = {1, 2, 3, 4, 5};
        SortAlgorithms.bubbleSort(a);
        assertEquals(4, SortAlgorithms.getLastComparisonCount());   // n-1

        int[] b = {1, 2, 3, 4, 5};
        SortAlgorithms.insertionSort(b);
        assertEquals(4, SortAlgorithms.getLastComparisonCount());   // n-1
    }

    // ---------- Book listesi ----------

    private void isbnSiraliMi(DynamicArray<Book> l) {
        assertEquals("9780000000001", l.get(0).isbn());
        assertEquals("9780000000002", l.get(1).isbn());
        assertEquals("9780000000003", l.get(2).isbn());
    }

    @Test
    void bubbleSortIsbnSiralar() {
        SortAlgorithms.bubbleSort(books, SortAlgorithms.BY_ISBN);
        isbnSiraliMi(books);
    }

    @Test
    void insertionSortIsbnSiralar() {
        SortAlgorithms.insertionSort(books, SortAlgorithms.BY_ISBN);
        isbnSiraliMi(books);
    }

    @Test
    void mergeSortIsbnSiralar() {
        SortAlgorithms.mergeSort(books, SortAlgorithms.BY_ISBN);
        isbnSiraliMi(books);
    }

    @Test
    void baslikaGoreSiralar() {
        SortAlgorithms.mergeSort(books, SortAlgorithms.BY_TITLE);
        assertEquals("Algoritmalar", books.get(0).title());
        assertEquals("Veri Tabanlari", books.get(1).title());
        assertEquals("Veri Yapilari", books.get(2).title());
    }

    @Test
    void yazaraGoreSiralar() {
        SortAlgorithms.insertionSort(books, SortAlgorithms.BY_AUTHOR);
        assertEquals("Cormen", books.get(0).author());
        assertEquals("Elmasri", books.get(1).author());
        assertEquals("Weiss", books.get(2).author());
    }

    @Test
    void siralamaKararlidir() {
        DynamicArray<Book> l = new DynamicArray<>();
        l.add(new Book("X1", "Java", "A Yazar", "9780000000011"));
        l.add(new Book("X2", "java", "B Yazar", "9780000000012"));
        l.add(new Book("X3", "JAVA", "C Yazar", "9780000000013"));

        SortAlgorithms.mergeSort(l, SortAlgorithms.BY_TITLE);   // üçü de eşit
        assertEquals("X1", l.get(0).id());
        assertEquals("X2", l.get(1).id());
        assertEquals("X3", l.get(2).id());
    }

    @Test
    void siraladiktanSonraIkiliAramaCalisir() {
        SortAlgorithms.mergeSort(books, SortAlgorithms.BY_ISBN);
        assertEquals(2, SearchAlgorithms.binarySearchByIsbn(books, "9780000000003"));
        assertEquals(0, SearchAlgorithms.binarySearchByIsbn(books, "9780000000001"));
    }

    @Test
    void bosListeVeNullParametre() {
        DynamicArray<Book> bos = new DynamicArray<>();
        SortAlgorithms.bubbleSort(bos, SortAlgorithms.BY_ISBN);
        SortAlgorithms.insertionSort(bos, SortAlgorithms.BY_ISBN);
        SortAlgorithms.mergeSort(bos, SortAlgorithms.BY_ISBN);
        assertEquals(0, bos.size());

        assertThrows(IllegalArgumentException.class,
                () -> SortAlgorithms.mergeSort((DynamicArray<Book>) null, SortAlgorithms.BY_ISBN));
        assertThrows(IllegalArgumentException.class,
                () -> SortAlgorithms.mergeSort(books, null));
    }
}