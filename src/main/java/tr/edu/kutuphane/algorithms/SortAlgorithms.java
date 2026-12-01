package tr.edu.kutuphane.algorithms;

import java.util.Comparator;
import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;

/**
 * 4. kişi: Sıralama algoritmaları için ortak sınıf.
 *
 * Kurallar:
 *  - Tüm metotlar ARTAN sıralar ve verilen diziyi/listeyi yerinde değiştirir (void).
 *  - null argüman verilirse IllegalArgumentException fırlatılır.
 *  - Üç algoritma da kararlıdır (stable): eşit anahtarlı elemanların sırası korunur.
 *  - BY_ISBN   : String.compareTo (SearchAlgorithms.binarySearchByIsbn ile aynı sıra).
 *  - BY_TITLE  : başlık, büyük/küçük harf duyarsız.
 *  - BY_AUTHOR : yazar, büyük/küçük harf duyarsız.
 *
 * Karmaşıklık özeti:
 *  - Bubble Sort    : en iyi O(n), ortalama/en kötü O(n^2), alan O(1)
 *  - Insertion Sort : en iyi O(n), ortalama/en kötü O(n^2), alan O(1)
 *  - Merge Sort     : her durumda O(n log n), alan O(n)
 */
public final class SortAlgorithms {

    /** ISBN'e göre artan karşılaştırma. */
    public static final Comparator<Book> BY_ISBN =
            (a, b) -> a.isbn().compareTo(b.isbn());

    /** Başlığa göre artan karşılaştırma (büyük/küçük harf duyarsız). */
    public static final Comparator<Book> BY_TITLE =
            (a, b) -> a.title().compareToIgnoreCase(b.title());

    /** Yazara göre artan karşılaştırma (büyük/küçük harf duyarsız). */
    public static final Comparator<Book> BY_AUTHOR =
            (a, b) -> a.author().compareToIgnoreCase(b.author());

    /** Son sıralama çağrısında yapılan eleman karşılaştırması sayısı. */
    private static long comparisonCount = 0;

    private SortAlgorithms() { }

    public static long getLastComparisonCount() {
        return comparisonCount;
    }

    // =====================================================
    //  BUBBLE SORT (int[])
    // =====================================================

    /** Yan yana elemanları karşılaştırıp yer değiştirir. Takas olmazsa erken biter. */
    public static void bubbleSort(int[] array) {
        checkNotNull(array);
        comparisonCount = 0;
        int n = array.length;
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                comparisonCount++;
                if (array[j] > array[j + 1]) {
                    int temp = array[j];
                    array[j] = array[j + 1];
                    array[j + 1] = temp;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;              // dizi zaten sıralı
            }
        }
    }

    // =====================================================
    //  INSERTION SORT (int[])
    // =====================================================

    /** Her elemanı, solundaki sıralı kısımda doğru yerine yerleştirir. */
    public static void insertionSort(int[] array) {
        checkNotNull(array);
        comparisonCount = 0;
        for (int i = 1; i < array.length; i++) {
            int key = array[i];
            int j = i - 1;
            while (j >= 0) {
                comparisonCount++;
                if (array[j] > key) {
                    array[j + 1] = array[j];   // büyüğü sağa kaydır
                    j--;
                } else {
                    break;
                }
            }
            array[j + 1] = key;
        }
    }

    // =====================================================
    //  MERGE SORT (int[])
    // =====================================================

    /** Diziyi ikiye böler, parçaları sıralar, sonra birleştirir. */
    public static void mergeSort(int[] array) {
        checkNotNull(array);
        comparisonCount = 0;
        if (array.length < 2) {
            return;
        }
        int[] temp = new int[array.length];
        mergeSort(array, temp, 0, array.length - 1);
    }

    private static void mergeSort(int[] array, int[] temp, int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(array, temp, left, mid);
        mergeSort(array, temp, mid + 1, right);
        merge(array, temp, left, mid, right);
    }

    private static void merge(int[] array, int[] temp, int left, int mid, int right) {
        for (int k = left; k <= right; k++) {
            temp[k] = array[k];            // aralığı geçici diziye kopyala
        }
        int i = left;                      // sol parça
        int j = mid + 1;                   // sağ parça
        int k = left;                      // yazılacak yer
        while (i <= mid && j <= right) {
            comparisonCount++;
            if (temp[i] <= temp[j]) {      // <= : kararlılığı korur
                array[k++] = temp[i++];
            } else {
                array[k++] = temp[j++];
            }
        }
        while (i <= mid) {                 // solda kalanlar
            array[k++] = temp[i++];
        }
        // sağda kalanlar zaten doğru yerinde
    }

    private static void checkNotNull(Object value) {
        if (value == null) {
            throw new IllegalArgumentException("Parametre null olamaz");
        }
    }
    // =====================================================
    //  DynamicArray<Book> SIRALAMALARI
    // =====================================================

    /** Bubble Sort: liste cmp kuralına göre artan sıralanır. */
    public static void bubbleSort(DynamicArray<Book> books, Comparator<Book> cmp) {
        checkNotNull(books);
        checkNotNull(cmp);
        comparisonCount = 0;
        int n = books.size();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) {
                comparisonCount++;
                if (cmp.compare(books.get(j), books.get(j + 1)) > 0) {
                    Book temp = books.get(j);
                    books.set(j, books.get(j + 1));
                    books.set(j + 1, temp);
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    /** Insertion Sort: liste cmp kuralına göre artan sıralanır. */
    public static void insertionSort(DynamicArray<Book> books, Comparator<Book> cmp) {
        checkNotNull(books);
        checkNotNull(cmp);
        comparisonCount = 0;
        for (int i = 1; i < books.size(); i++) {
            Book key = books.get(i);
            int j = i - 1;
            while (j >= 0) {
                comparisonCount++;
                if (cmp.compare(books.get(j), key) > 0) {
                    books.set(j + 1, books.get(j));
                    j--;
                } else {
                    break;
                }
            }
            books.set(j + 1, key);
        }
    }

    /** Merge Sort: liste cmp kuralına göre artan sıralanır. */
    public static void mergeSort(DynamicArray<Book> books, Comparator<Book> cmp) {
        checkNotNull(books);
        checkNotNull(cmp);
        comparisonCount = 0;
        int n = books.size();
        if (n < 2) {
            return;
        }
        Book[] array = new Book[n];
        for (int i = 0; i < n; i++) {
            array[i] = books.get(i);
        }
        Book[] temp = new Book[n];
        mergeSort(array, temp, 0, n - 1, cmp);
        for (int i = 0; i < n; i++) {
            books.set(i, array[i]);         // sıralı hali listeye geri yaz
        }
    }

    private static void mergeSort(Book[] array, Book[] temp, int left, int right,
                                  Comparator<Book> cmp) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(array, temp, left, mid, cmp);
        mergeSort(array, temp, mid + 1, right, cmp);
        merge(array, temp, left, mid, right, cmp);
    }

    private static void merge(Book[] array, Book[] temp, int left, int mid, int right,
                              Comparator<Book> cmp) {
        for (int k = left; k <= right; k++) {
            temp[k] = array[k];
        }
        int i = left;
        int j = mid + 1;
        int k = left;
        while (i <= mid && j <= right) {
            comparisonCount++;
            if (cmp.compare(temp[i], temp[j]) <= 0) {   // <= : kararlılık
                array[k++] = temp[i++];
            } else {
                array[k++] = temp[j++];
            }
        }
        while (i <= mid) {
            array[k++] = temp[i++];
        }
    }
}