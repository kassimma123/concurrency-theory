import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;

public class Main {

    private static final int INITIAL_SIZE = 50;
    private static final int OPS_PER_READER = 10;
    private static final int OPS_PER_WRITER = 5; // 5x add + 5x remove

    public static void main(String[] args) throws Exception {
        System.out.println("Rozgrzewka JVM...");
        measure("Coarse", 0, 10, 1);
        measure("Fine", 0, 10, 1);
        measure("RW", 0, 10, 1);

        long[] costsNanos = { 0, 10_000 }; // 0 us oraz 10 us (różne koszty operacji)
        String[] impls = { "Coarse", "Fine", "RW" };

        try (PrintWriter out = new PrintWriter(new FileWriter("results.csv"))) {
            out.println("impl,cost_us,readers,writers,time_ms");

            for (long cost : costsNanos) {
                long costUs = cost / 1000;
                for (String impl : impls) {
                    System.out.println("Testuję: " + impl + ", koszt = " + costUs + " us");
                    for (int readers = 10; readers <= 100; readers += 10) {
                        for (int writers = 1; writers <= 10; writers++) {
                            double timeMs = measure(impl, cost, readers, writers);
                            out.printf("%s,%d,%d,%d,%.3f%n",
                                    impl, costUs, readers, writers, timeMs);
                        }
                    }
                }
            }
        }
        System.out.println("Gotowe! Wyniki zapisane w results.csv");
    }

    private static ConcurrentList<Object> createList(String impl, long costNanos) {
        return switch (impl) {
            case "Coarse" -> new CoarseGrainedList<>(costNanos);
            case "Fine" -> new FineGrainedList<>(costNanos);
            case "RW" -> new ReadersWritersList<>(costNanos);
            default -> throw new IllegalArgumentException(impl);
        };
    }

    private static double measure(String impl, long costNanos, int readers, int writers)
            throws InterruptedException {
        ConcurrentList<Object> list = createList(impl, costNanos);
        for (int i = 0; i < INITIAL_SIZE; i++) {
            list.add(i);
        }

        CountDownLatch startGate = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>(readers + writers);

        for (int i = 0; i < readers; i++) {
            threads.add(new Thread(() -> {
                try {
                    startGate.await();
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    for (int op = 0; op < OPS_PER_READER; op++) {
                        list.contains(rnd.nextInt(INITIAL_SIZE * 2));
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }

        for (int i = 0; i < writers; i++) {
            threads.add(new Thread(() -> {
                try {
                    startGate.await();
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    for (int op = 0; op < OPS_PER_WRITER; op++) {
                        int val = rnd.nextInt(INITIAL_SIZE * 2);
                        list.add(val);
                        list.remove(val);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }));
        }

        for (Thread t : threads)
            t.start();

        long t0 = System.nanoTime();
        startGate.countDown();
        for (Thread t : threads)
            t.join();
        return (System.nanoTime() - t0) / 1_000_000.0;
    }
}