package tr.edu.kutuphane.algorithms;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;

class SearchAlgorithmsTest {

    private int[] unsorted;
    private int[] sorted;
    private DynamicArray<Book> books;   // ISBN'e göre artan sıralı

    @BeforeEach
    void setUp() {
        unsorted = new int[] {7, 3, 9, 1, 5};
        sorted = new int[] {1, 3, 5, 7, 9, 11, 13};

        books = new DynamicArray<>();
        books.add(new Book("B1", "Algoritmalar", "Cormen", "9780000000001"));
        books.add(new Book("B2", "Veri Yapilari", "Weiss", "9780000000002"));
        books.add(new Book("B3", "Veri Tabanlari", "Elmasri", "9780000000003"));
    }

    // ---------- linearSearch (int[]) ----------

    @Test
    void linearSearch_ortadakiElemaniBulur() {
        assertEquals(3, SearchAlgorithms.linearSearch(unsorted, 1));
    }

    @Test
    void linearSearch_ilkVeSonElemaniBulur() {
        assertEquals(0, SearchAlgorithms.linearSearch(unsorted, 7));
        assertEquals(4, SearchAlgorithms.linearSearch(unsorted, 5));
    }

    @Test
    void linearSearch_olmayanElemanIcinNotFoundDoner() {
        assertEquals(SearchAlgorithms.NOT_FOUND, SearchAlgorithms.linearSearch(unsorted, 100));
    }

    @Test
    void linearSearch_bosDiziVeTekrarEdenEleman() {
        assertEquals(-1, SearchAlgorithms.linearSearch(new int[0], 1));
        assertEquals(1, SearchAlgorithms.linearSearch(new int[] {4, 2, 2, 8}, 2)); // ilk indeks
    }

    @Test
    void linearSearch_nullDiziHataFirlatir() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchAlgorithms.linearSearch(null, 1));
    }

    // ---------- binarySearch (int[]) ----------

    @Test
    void binarySearch_ilkOrtaSonElemaniBulur() {
        assertEquals(0, SearchAlgorithms.binarySearch(sorted, 1));
        assertEquals(3, SearchAlgorithms.binarySearch(sorted, 7));
        assertEquals(5, SearchAlgorithms.binarySearch(sorted, 11));
        assertEquals(6, SearchAlgorithms.binarySearch(sorted, 13));
    }

    @Test
    void binarySearch_olmayanDegerlerIcinNotFoundDoner() {
        assertEquals(-1, SearchAlgorithms.binarySearch(sorted, 8));   // araya düşen
        assertEquals(-1, SearchAlgorithms.binarySearch(sorted, 0));   // küçükten küçük
        assertEquals(-1, SearchAlgorithms.binarySearch(sorted, 99));  // büyükten büyük
    }

    @Test
    void binarySearch_tekElemanliVeBosDizi() {
        assertEquals(0, SearchAlgorithms.binarySearch(new int[] {4}, 4));
        assertEquals(-1, SearchAlgorithms.binarySearch(new int[] {4}, 5));
        assertEquals(-1, SearchAlgorithms.binarySearch(new int[0], 4));
    }

    @Test
    void binarySearch_nullDiziHataFirlatir() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchAlgorithms.binarySearch(null, 1));
    }

    // ---------- Book aramaları ----------

    @Test
    void linearSearchByIsbn_tireliVeBoslukluGirisiBulur() {
        assertEquals(1, SearchAlgorithms.linearSearchByIsbn(books, "978-0-00-000000-2"));
        assertEquals(0, SearchAlgorithms.linearSearchByIsbn(books, " 9780000000001 "));
    }

    @Test
    void linearSearchByIsbn_olmayanIsbnNotFoundDoner() {
        assertEquals(-1, SearchAlgorithms.linearSearchByIsbn(books, "9789999999999"));
    }

    @Test
    void linearSearchByTitle_kismiVeBuyukKucukHarfDuyarsiz() {
        assertEquals(2, SearchAlgorithms.linearSearchByTitle(books, "veri").size());
        assertEquals(2, SearchAlgorithms.linearSearchByTitle(books, "VERI").size());
        assertEquals(1, SearchAlgorithms.linearSearchByTitle(books, "algo").size());
    }

    @Test
    void linearSearchByTitle_eslesmeYoksaBosListeDoner() {
        DynamicArray<Book> result = SearchAlgorithms.linearSearchByTitle(books, "java");
        assertEquals(0, result.size());
    }

    @Test
    void linearSearchByTitle_bosAnahtarHepsiniDoner() {
        assertEquals(3, SearchAlgorithms.linearSearchByTitle(books, "").size());
    }

    @Test
    void binarySearchByIsbn_siraliListedeBulur() {
        assertEquals(0, SearchAlgorithms.binarySearchByIsbn(books, "9780000000001"));
        assertEquals(2, SearchAlgorithms.binarySearchByIsbn(books, "9780000000003"));
    }

    @Test
    void binarySearchByIsbn_olmayanIsbnVeBosListe() {
        assertEquals(-1, SearchAlgorithms.binarySearchByIsbn(books, "9780000000009"));
        assertEquals(-1, SearchAlgorithms.binarySearchByIsbn(new DynamicArray<>(), "9780000000001"));
    }

    @Test
    void bookAramalari_nullParametreHataFirlatir() {
        assertThrows(IllegalArgumentException.class,
                () -> SearchAlgorithms.linearSearchByIsbn(null, "9780000000001"));
        assertThrows(IllegalArgumentException.class,
                () -> SearchAlgorithms.binarySearchByIsbn(books, null));
        assertThrows(IllegalArgumentException.class,
                () -> SearchAlgorithms.linearSearchByTitle(books, null));
    }
}