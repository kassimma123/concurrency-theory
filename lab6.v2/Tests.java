import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class Tests {

    public static void main(String[] args) throws Exception {
        System.out.println("--- C0: CoarseGrainedList ---");
        runTests(false);

        System.out.println();
        System.out.println("--- C1: FineGrainedList ---");
        runTests(true);
    }

    static void runTests(boolean fine) throws Exception {
        testSequential(fine);
        System.out.println("Zadanie 1 (testy sekwencyjne): OK");

        testConcurrentAdd(fine);
        System.out.println("Zadanie 2A (rownoczesne dodawanie 8x1000): OK");

        testConcurrentRemove(fine);
        System.out.println("Zadanie 2B (rownoczesne usuwanie 8x1000): OK");

        int winsT1 = testRaceRemove(fine);
        System.out.println("Zadanie 2C (wyscig dwoch usuniec, 200 prob): OK (watek 1 wygral " + winsT1 + "/200 razy)");
    }

    static ConcurrentList<Integer> createList(boolean fine) {
        if (fine) {
            return new FineGrainedList<>();
        }
        return new CoarseGrainedList<>();
    }

    static List<Integer> getSnapshot(ConcurrentList<Integer> list) {
        if (list instanceof FineGrainedList) {
            return ((FineGrainedList<Integer>) list).snapshot();
        }
        return ((CoarseGrainedList<Integer>) list).snapshot();
    }

    // Zadanie 1: testy sekwencyjne
    static void testSequential(boolean fine) {
        ConcurrentList<Integer> list = createList(fine);

        // 1. pusta lista
        if (list.contains(10)) throw new AssertionError("Pusta lista nie powinna miec 10");
        if (list.remove(10)) throw new AssertionError("Remove na pustej liscie powinno dac false");

        // 2. pierwszy element i szukanie
        if (!list.add(10)) throw new AssertionError("add(10) powinno dac true");
        if (!list.contains(10)) throw new AssertionError("Powinno zawierac 10");
        if (list.contains(99)) throw new AssertionError("Nie powinno zawierac 99");
        if (list.remove(99)) throw new AssertionError("remove(99) powinno dac false");
        if (!list.remove(10)) throw new AssertionError("remove(10) powinno dac true");

        // 3. usuwanie pierwszego, srodkowego i ostatniego elementu
        list.add(1);
        list.add(2);
        list.add(3);
        list.add(4);
        if (!list.remove(1) || !getSnapshot(list).equals(List.of(2, 3, 4))) {
            throw new AssertionError("Blad usuwania pierwszego elementu");
        }
        if (!list.remove(3) || !getSnapshot(list).equals(List.of(2, 4))) {
            throw new AssertionError("Blad usuwania srodkowego elementu");
        }
        if (!list.remove(4) || !getSnapshot(list).equals(List.of(2))) {
            throw new AssertionError("Blad usuwania ostatniego elementu");
        }
        if (!list.remove(2) || !getSnapshot(list).isEmpty()) {
            throw new AssertionError("Lista powinna byc pusta");
        }

        // 4. duplikaty i usuwanie pierwszego wystapienia
        list.add(10);
        list.add(20);
        list.add(10);
        if (!list.contains(10)) throw new AssertionError("Brak 10");
        if (!list.remove(10)) throw new AssertionError("Pierwsze remove(10) nie zadzialalo");
        if (!getSnapshot(list).equals(List.of(20, 10))) {
            throw new AssertionError("Powinno zostac [20, 10]");
        }
        if (!list.contains(10)) throw new AssertionError("Drugie 10 powinno dalej byc");
        if (!list.remove(10)) throw new AssertionError("Drugie remove(10) nie zadzialalo");
        if (list.contains(10)) throw new AssertionError("Nie powinno juz byc 10");
        if (!list.contains(20)) throw new AssertionError("Powinno dalej byc 20");

        // 5. null -> NullPointerException
        checkNull(list);
    }

    static void checkNull(ConcurrentList<Integer> list) {
        try {
            list.contains(null);
            throw new AssertionError("contains(null) nie rzucilo wyjatku");
        } catch (NullPointerException e) {
            // ok
        }
        try {
            list.add(null);
            throw new AssertionError("add(null) nie rzucilo wyjatku");
        } catch (NullPointerException e) {
            // ok
        }
        try {
            list.remove(null);
            throw new AssertionError("remove(null) nie rzucilo wyjatku");
        } catch (NullPointerException e) {
            // ok
        }
    }

    // Zadanie 2A: rownoczesne dodawanie
    static void testConcurrentAdd(boolean fine) throws Exception {
        ConcurrentList<Integer> list = createList(fine);
        CountDownLatch start = new CountDownLatch(1);
        AtomicBoolean error = new AtomicBoolean(false);
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < 8; t++) {
            final int from = t * 1000;
            Thread th = new Thread(() -> {
                try {
                    start.await();
                    for (int v = from; v < from + 1000; v++) {
                        if (!list.add(v)) {
                            error.set(true);
                        }
                    }
                } catch (Exception e) {
                    error.set(true);
                }
            });
            threads.add(th);
            th.start();
        }

        start.countDown();
        waitForThreads(threads, error);

        for (int v = 0; v < 8000; v++) {
            if (!list.contains(v)) {
                throw new AssertionError("Brak wartosci: " + v);
            }
        }
    }

    // Zadanie 2B: rownoczesne usuwanie
    static void testConcurrentRemove(boolean fine) throws Exception {
        ConcurrentList<Integer> list = createList(fine);
        for (int v = 0; v < 8000; v++) {
            list.add(v);
        }

        CountDownLatch start = new CountDownLatch(1);
        AtomicBoolean error = new AtomicBoolean(false);
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < 8; t++) {
            final int from = t * 1000;
            Thread th = new Thread(() -> {
                try {
                    start.await();
                    for (int v = from; v < from + 1000; v++) {
                        if (!list.remove(v)) {
                            error.set(true);
                        }
                    }
                } catch (Exception e) {
                    error.set(true);
                }
            });
            threads.add(th);
            th.start();
        }

        start.countDown();
        waitForThreads(threads, error);

        for (int v = 0; v < 8000; v++) {
            if (list.contains(v)) {
                throw new AssertionError("Element nie zostal usuniety: " + v);
            }
        }
    }

    // Zadanie 2C: wyscig dwoch usuniec
    static int testRaceRemove(boolean fine) throws Exception {
        int winsT1 = 0;
        for (int i = 0; i < 200; i++) {
            ConcurrentList<Integer> list = createList(fine);
            list.add(42);

            CountDownLatch start = new CountDownLatch(1);
            AtomicBoolean error = new AtomicBoolean(false);
            AtomicBoolean res1 = new AtomicBoolean();
            AtomicBoolean res2 = new AtomicBoolean();

            Thread t1 = new Thread(() -> {
                try {
                    start.await();
                    res1.set(list.remove(42));
                } catch (Exception e) {
                    error.set(true);
                }
            });
            Thread t2 = new Thread(() -> {
                try {
                    start.await();
                    res2.set(list.remove(42));
                } catch (Exception e) {
                    error.set(true);
                }
            });

            t1.start();
            t2.start();
            start.countDown();
            waitForThreads(List.of(t1, t2), error);

            if (res1.get() == res2.get() || list.contains(42)) {
                throw new AssertionError("Blad wyscigu w probie " + i);
            }
            if (res1.get()) {
                winsT1++;
            }
        }
        return winsT1;
    }

    static void waitForThreads(List<Thread> threads, AtomicBoolean error) throws Exception {
        for (Thread t : threads) {
            t.join(30_000);
            if (t.isAlive()) {
                throw new AssertionError("Watek przekroczyl limit czasu!");
            }
        }
        if (error.get()) {
            throw new AssertionError("Wystapil blad w watku!");
        }
    }
}
