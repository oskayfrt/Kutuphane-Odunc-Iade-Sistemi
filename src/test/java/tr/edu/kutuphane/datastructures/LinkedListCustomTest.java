package tr.edu.kutuphane.datastructures;

import org.junit.jupiter.api.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class LinkedListCustomTest {

    @Test
    void newListShouldBeEmpty() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    void addFirstAndAddLastShouldMaintainOrder() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        list.addLast("B");
        list.addFirst("A");
        list.addLast("C");

        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    void removeFirstMiddleAndLastShouldKeepHeadAndTailConsistent() {
        LinkedListCustom<Integer> list = new LinkedListCustom<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Ortadaki düğümü sil
        assertTrue(list.remove(20));
        assertEquals(2, list.size());
        assertEquals(10, list.get(0));
        assertEquals(30, list.get(1));

        // Son düğümü (tail) sil ve sonrasında yeni eleman ekleyerek tail bağlantısını doğrula
        assertTrue(list.remove(30));
        assertEquals(1, list.size());
        list.add(40);
        assertEquals(2, list.size());
        assertEquals(40, list.get(1));

        // İlk düğümleri silerek listeyi tamamen boşalt
        assertTrue(list.remove(10));
        assertTrue(list.remove(40));
        assertTrue(list.isEmpty());
    }

    @Test
    void findFilterAndReplaceFirstShouldWorkCorrectly() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        list.add("Kitap-1");
        list.add("Kitap-2");
        list.add("Dergi-1");

        assertEquals("Kitap-2", list.find(s -> s.endsWith("2")));

        LinkedListCustom<String> filtered = list.filter(s -> s.startsWith("Kitap"));
        assertEquals(2, filtered.size());

        assertTrue(list.replaceFirst(s -> s.equals("Kitap-1"), "Kitap-1-Guncel"));
        assertEquals("Kitap-1-Guncel", list.get(0));
    }

    @Test
    void getFirstGetLastAndRemoveLastShouldMaintainHeadAndTail() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        list.add("A");
        list.add("B");
        list.add("C");

        assertEquals("A", list.getFirst());
        assertEquals("C", list.getLast());

        assertEquals("C", list.removeLast());
        assertEquals(2, list.size());
        assertEquals("B", list.getLast());

        assertEquals("B", list.removeLast());
        assertEquals("A", list.getFirst());
        assertEquals("A", list.getLast());

        assertEquals("A", list.removeLast());
        assertTrue(list.isEmpty());

        // Boşaltıldıktan sonra tekrar ekleme tutarlılığını doğrula
        list.add("Yeni");
        assertEquals("Yeni", list.getFirst());
        assertEquals("Yeni", list.getLast());
    }

    @Test
    void reverseShouldInvertOrderInPlaceAndKeepTailValid() {
        LinkedListCustom<Integer> list = new LinkedListCustom<>();
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);

        list.reverse();

        assertEquals("[4, 3, 2, 1]", list.toString());
        assertEquals(4, list.getFirst());
        assertEquals(1, list.getLast());

        // Ters çevrildikten sonra tail bağlantısının kopmadığını doğrula
        list.addLast(0);
        assertEquals("[4, 3, 2, 1, 0]", list.toString());
        assertEquals(0, list.getLast());
    }

    @Test
    void countAndAnyMatchShouldEvaluatePredicatesCorrectly() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        list.add("Roman-1");
        list.add("Roman-2");
        list.add("Bilim-1");

        assertEquals(2, list.count(s -> s.startsWith("Roman")));
        assertEquals(0, list.count(s -> s.startsWith("Tarih")));
        assertTrue(list.anyMatch(s -> s.equals("Bilim-1")));
        assertFalse(list.anyMatch(s -> s.equals("Felsefe-1")));
    }

    @Test
    void iteratorShouldTraverseAllElementsAndThrowAtEnd() {
        LinkedListCustom<String> list = new LinkedListCustom<>();
        list.add("Bir");
        list.add("Iki");
        list.add("Uc");

        StringBuilder combined = new StringBuilder();
        for (String item : list) {
            combined.append(item).append("-");
        }
        assertEquals("Bir-Iki-Uc-", combined.toString());

        Iterator<String> iterator = list.iterator();
        assertEquals("Bir", iterator.next());
        assertEquals("Iki", iterator.next());
        assertEquals("Uc", iterator.next());
        assertFalse(iterator.hasNext());
        assertThrows(NoSuchElementException.class, iterator::next);
    }

    @Test
    void emptyListAndInvalidIndexOperationsShouldThrowExceptions() {
        LinkedListCustom<String> list = new LinkedListCustom<>();

        assertEquals("[]", list.toString());
        assertThrows(IllegalStateException.class, list::getFirst);
        assertThrows(IllegalStateException.class, list::getLast);
        assertThrows(IllegalStateException.class, list::removeFirst);
        assertThrows(IllegalStateException.class, list::removeLast);
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.removeAt(-1));

        list.add("Tek");
        assertEquals("Tek", list.set(0, "Guncel"));
        assertEquals("Guncel", list.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(1));

        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }
}