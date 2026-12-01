package tr.edu.kutuphane.algorithms;

import tr.edu.kutuphane.datastructures.DynamicArray;
import tr.edu.kutuphane.model.Book;

/**
 * 4. kişi: Arama algoritmaları için ortak sınıf.
 *
 * Kurallar:
 *  - Bulunamadı durumunda tüm index döndüren metotlar NOT_FOUND (-1) döner.
 *  - null argüman verilirse IllegalArgumentException fırlatılır.
 *  - binarySearch metotları yalnızca ARTAN sıralı diziyle doğru çalışır.
 */
public final class SearchAlgorithms {

    /** Aranan eleman bulunamadığında dönen değer. */
    public static final int NOT_FOUND = -1;

    private SearchAlgorithms() { }

    /**
     * Doğrusal arama: baştan sona tek tek bakar.
     * Dizinin sıralı olması gerekmez.
     * @return ilk bulunan elemanın indeksi, yoksa NOT_FOUND
     */
    public static int linearSearch(int[] array, int target) {
        if (array == null) {
            throw new IllegalArgumentException("Dizi null olamaz");
        }
        for (int i = 0; i < array.length; i++) {
            if (array[i] == target) {
                return i;
            }
        }
        return NOT_FOUND;
    }

    /**
     * İkili arama: her adımda aralığı yarıya böler.
     * Dizi ARTAN sıralı olmalıdır.
     * @return bulunan elemanın indeksi, yoksa NOT_FOUND
     */
    public static int binarySearch(int[] array, int target) {
        if (array == null) {
            throw new IllegalArgumentException("Dizi null olamaz");
        }
        int low = 0;
        int high = array.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;   // taşmayı önler
            if (array[mid] == target) {
                return mid;
            } else if (array[mid] < target) {
                low = mid + 1;                  // sağ yarıya geç
            } else {
                high = mid - 1;                 // sol yarıya geç
            }
        }
        return NOT_FOUND;
    }

    /**
     * ISBN'e göre doğrusal arama (tam eşleşme).
     * Aranan ISBN, Book sınıfındaki gibi normalize edilir.
     */
    public static int linearSearchByIsbn(DynamicArray<Book> books, String isbn) {
        if (books == null || isbn == null) {
            throw new IllegalArgumentException("Parametreler null olamaz");
        }
        String key = normalizeIsbn(isbn);
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).isbn().equals(key)) {
                return i;
            }
        }
        return NOT_FOUND;
    }

    /**
     * Başlığa göre doğrusal arama (kısmi eşleşme, büyük/küçük harf fark etmez).
     * Eşleşen tüm kitapları yeni bir DynamicArray içinde döndürür.
     * Hiç eşleşme yoksa boş DynamicArray döner (null dönmez).
     */
    public static DynamicArray<Book> linearSearchByTitle(DynamicArray<Book> books, String keyword) {
        if (books == null || keyword == null) {
            throw new IllegalArgumentException("Parametreler null olamaz");
        }
        DynamicArray<Book> result = new DynamicArray<>();
        for (int i = 0; i < books.size(); i++) {
            Book book = books.get(i);
            if (containsIgnoreCase(book.title(), keyword)) {
                result.add(book);
            }
        }
        return result;
    }

    /**
     * ISBN'e göre ikili arama. Liste ISBN'e göre ARTAN sıralı olmalıdır
     * (String.compareTo sırası).
     */
    public static int binarySearchByIsbn(DynamicArray<Book> books, String isbn) {
        if (books == null || isbn == null) {
            throw new IllegalArgumentException("Parametreler null olamaz");
        }
        String key = normalizeIsbn(isbn);
        int low = 0;
        int high = books.size() - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int cmp = books.get(mid).isbn().compareTo(key);
            if (cmp == 0) {
                return mid;
            } else if (cmp < 0) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return NOT_FOUND;
    }

    // ---------- Yardımcı metotlar ----------

    /** Boşluk ve tireleri siler, harfleri büyütür (Book.normalizeIsbn ile aynı mantık). */
    private static String normalizeIsbn(String isbn) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < isbn.length(); i++) {
            char c = isbn.charAt(i);
            if (c != '-' && !Character.isWhitespace(c)) {
                sb.append(Character.toUpperCase(c));
            }
        }
        return sb.toString();
    }

    /** text içinde part geçiyor mu? (hazır contains/indexOf kullanmadan) */
    private static boolean containsIgnoreCase(String text, String part) {
        int n = text.length();
        int m = part.length();
        if (m == 0) {
            return true;
        }
        for (int i = 0; i <= n - m; i++) {
            int j = 0;
            while (j < m && Character.toLowerCase(text.charAt(i + j))
                    == Character.toLowerCase(part.charAt(j))) {
                j++;
            }
            if (j == m) {
                return true;
            }
        }
        return false;
    }
}