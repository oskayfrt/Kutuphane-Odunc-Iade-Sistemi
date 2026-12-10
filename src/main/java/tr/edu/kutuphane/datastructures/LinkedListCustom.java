package tr.edu.kutuphane.datastructures;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * 3. kişi: Kütüphane ödünç alma modülü için hazır koleksiyon kullanılmadan
 * geliştirilmiş özel tek yönlü bağlı liste (Singly Linked List) veri yapısı.
 *
 * @param <T> Listede tutulacak veri tipi
 */
public class LinkedListCustom<T> implements Iterable<T> {

    private static final class Node<T> {
        private T value;
        private Node<T> next;

        private Node(T value) {
            this.value = value;
        }
    }

    private Node<T> head;
    private Node<T> tail;
    private int size;

    /**
     * Listedeki toplam eleman sayısını döndürür. Zaman karmaşıklığı: O(1).
     */
    public int size() {
        return size;
    }

    /**
     * Listenin boş olup olmadığını kontrol eder. Zaman karmaşıklığı: O(1).
     */
    public boolean isEmpty() {
        return size == 0;
    }

    /**
     * Listenin sonuna yeni bir eleman ekler. Zaman karmaşıklığı: O(1).
     */
    public void add(T value) {
        addLast(value);
    }

    /**
     * Tail işaretçisini kullanarak listenin sonuna eleman ekler. Zaman karmaşıklığı: O(1).
     */
    public void addLast(T value) {
        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
            tail = newNode;
        } else {
            tail.next = newNode;
            tail = newNode;
        }
        tail.next = null;
        size++;
    }

    /**
     * Listenin başına yeni bir eleman ekler. Zaman karmaşıklığı: O(1).
     */
    public void addFirst(T value) {
        Node<T> newNode = new Node<>(value);
        if (head == null) {
            head = newNode;
            tail = newNode;
            tail.next = null;
        } else {
            newNode.next = head;
            head = newNode;
        }
        size++;
    }

    /**
     * Listenin ilk elemanını döndürür. Zaman karmaşıklığı: O(1).
     *
     * @throws IllegalStateException Liste boşsa fırlatılır
     */
    public T getFirst() {
        if (head == null) {
            throw new IllegalStateException("Liste boş!");
        }
        return head.value;
    }

    /**
     * Listenin son elemanını döndürür. Zaman karmaşıklığı: O(1).
     *
     * @throws IllegalStateException Liste boşsa fırlatılır
     */
    public T getLast() {
        if (tail == null) {
            throw new IllegalStateException("Liste boş!");
        }
        return tail.value;
    }

    /**
     * Belirtilen indeksteki elemanı döndürür. Zaman karmaşıklığı: O(n).
     */
    public T get(int index) {
        checkIndex(index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        return current.value;
    }

    /**
     * Belirtilen indeksteki düğümün değerini günceller ve eski değeri döndürür.
     * Zaman karmaşıklığı: O(n).
     */
    public T set(int index, T newValue) {
        checkIndex(index);
        Node<T> current = head;
        for (int i = 0; i < index; i++) {
            current = current.next;
        }
        T oldValue = current.value;
        current.value = newValue;
        return oldValue;
    }

    /**
     * Koşulu sağlayan ilk elemanı bulup döndürür, bulamazsa null döner.
     * Zaman karmaşıklığı: O(n).
     */
    public T find(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Arama koşulu null olamaz");
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.value)) {
                return current.value;
            }
            current = current.next;
        }
        return null;
    }

    /**
     * Koşulu sağlayan en az bir elemanın listede bulunup bulunmadığını kontrol eder.
     * Zaman karmaşıklığı: O(n).
     */
    public boolean anyMatch(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Koşul null olamaz");
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.value)) {
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * Koşulu sağlayan elemanların sayısını yeni liste oluşturmadan hesaplar.
     * Zaman karmaşıklığı: O(n), Ek alan karmaşıklığı: O(1).
     */
    public int count(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Sayım koşulu null olamaz");
        int matched = 0;
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.value)) {
                matched++;
            }
            current = current.next;
        }
        return matched;
    }

    /**
     * Değerin listede olup olmadığını kontrol eder. Zaman karmaşıklığı: O(n).
     */
    public boolean contains(T value) {
        return indexOf(value) != -1;
    }

    /**
     * Aranan değerin indeksini döndürür, yoksa -1 döner. Zaman karmaşıklığı: O(n).
     */
    public int indexOf(T value) {
        Node<T> current = head;
        int index = 0;
        while (current != null) {
            if (Objects.equals(current.value, value)) {
                return index;
            }
            current = current.next;
            index++;
        }
        return -1;
    }

    /**
     * Koşulu sağlayan ilk düğümün değerini yeni değerle günceller (İade güncellemesi için).
     * Zaman karmaşıklığı: O(n).
     */
    public boolean replaceFirst(Predicate<T> predicate, T newValue) {
        Objects.requireNonNull(predicate, "Koşul null olamaz");
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.value)) {
                current.value = newValue;
                return true;
            }
            current = current.next;
        }
        return false;
    }

    /**
     * İlk elemanı siler ve değerini döndürür. Head, tail ve size tutarlılığını korur.
     * Zaman karmaşıklığı: O(1).
     */
    public T removeFirst() {
        if (head == null) {
            throw new IllegalStateException("Liste boş!");
        }
        T removedValue = head.value;
        head = head.next;
        size--;
        if (head == null) {
            tail = null;
        }
        return removedValue;
    }

    /**
     * Son elemanı siler ve değerini döndürür. Tek yönlü listede sondan önceki düğüme
     * ulaşmak için liste baştan taranır. Zaman karmaşıklığı: O(n).
     */
    public T removeLast() {
        if (head == null) {
            throw new IllegalStateException("Liste boş!");
        }
        if (head == tail) {
            T removedValue = head.value;
            head = null;
            tail = null;
            size = 0;
            return removedValue;
        }

        Node<T> prev = head;
        while (prev.next != tail) {
            prev = prev.next;
        }
        T removedValue = tail.value;
        tail = prev;
        tail.next = null;
        size--;
        return removedValue;
    }

    /**
     * Verilen değere eşit olan ilk düğümü listeden siler. Zaman karmaşıklığı: O(n).
     */
    public boolean remove(T value) {
        return removeIfFirst(item -> Objects.equals(item, value));
    }

    /**
     * Verilen koşulu sağlayan ilk düğümü listeden siler.
     * İlk, orta ve son düğüm silinirken head, tail ve size tutarlı kalır.
     * Zaman karmaşıklığı: O(n).
     */
    public boolean removeIfFirst(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Koşul null olamaz");
        if (head == null) {
            return false;
        }

        if (predicate.test(head.value)) {
            head = head.next;
            size--;
            if (head == null) {
                tail = null;
            }
            return true;
        }

        Node<T> prev = head;
        Node<T> current = head.next;

        while (current != null) {
            if (predicate.test(current.value)) {
                prev.next = current.next;
                if (current == tail) {
                    tail = prev;
                    tail.next = null;
                }
                size--;
                return true;
            }
            prev = current;
            current = current.next;
        }
        return false;
    }

    /**
     * Belirtilen indeksteki düğümü siler ve değerini döndürür. Zaman karmaşıklığı: O(n).
     */
    public T removeAt(int index) {
        checkIndex(index);
        if (index == 0) {
            return removeFirst();
        }
        Node<T> prev = head;
        for (int i = 0; i < index - 1; i++) {
            prev = prev.next;
        }
        Node<T> target = prev.next;
        prev.next = target.next;
        if (target == tail) {
            tail = prev;
            tail.next = null;
        }
        size--;
        return target.value;
    }

    /**
     * Bağlı listeyi ek bellek kullanmadan yerinde (in-place) ters çevirir.
     * Zaman karmaşıklığı: O(n), Ek alan karmaşıklığı: O(1).
     */
    public void reverse() {
        if (size <= 1) {
            return;
        }
        Node<T> prev = null;
        Node<T> current = head;
        tail = head;

        while (current != null) {
            Node<T> nextNode = current.next;
            current.next = prev;
            prev = current;
            current = nextNode;
        }
        head = prev;
        tail.next = null;
    }

    /**
     * Bağlı listedeki tüm elemanları baştan sona dolaşır. Zaman karmaşıklığı: O(n).
     */
    @Override
    public void forEach(Consumer<? super T> action) {
        Objects.requireNonNull(action, "İşlem null olamaz");
        Node<T> current = head;
        while (current != null) {
            action.accept(current.value);
            current = current.next;
        }
    }

    /**
     * Koşula uyan elemanları içeren yeni bir LinkedListCustom döndürür.
     * Zaman karmaşıklığı: O(n).
     */
    public LinkedListCustom<T> filter(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Filtre koşulu null olamaz");
        LinkedListCustom<T> filtered = new LinkedListCustom<>();
        Node<T> current = head;
        while (current != null) {
            if (predicate.test(current.value)) {
                filtered.addLast(current.value);
            }
            current = current.next;
        }
        return filtered;
    }

    /**
     * Listeyi tamamen temizler; head ve tail null olur. Zaman karmaşıklığı: O(1).
     */
    public void clear() {
        head = null;
        tail = null;
        size = 0;
    }

    /**
     * Enhanced for-each döngüleri için özel yineleyici (Iterator) döndürür.
     */
    @Override
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private Node<T> current = head;

            @Override
            public boolean hasNext() {
                return current != null;
            }

            @Override
            public T next() {
                if (current == null) {
                    throw new NoSuchElementException("Bağlı listede başka eleman yok.");
                }
                T value = current.value;
                current = current.next;
                return value;
            }
        };
    }

    /**
     * Liste içeriğini okunabilir metin formatında döndürür. Zaman karmaşıklığı: O(n).
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        Node<T> current = head;
        while (current != null) {
            sb.append(current.value);
            if (current.next != null) {
                sb.append(", ");
            }
            current = current.next;
        }
        sb.append("]");
        return sb.toString();
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Geçersiz indeks: " + index + ", Boyut: " + size);
        }
    }
}