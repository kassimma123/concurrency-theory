import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class FineGrainedList<E> implements ConcurrentList<E> {

    private static class Node<E> {
        E item;
        Node<E> next;
        final Lock lock = new ReentrantLock();

        Node(E item) {
            this.item = item;
            this.next = null;
        }

        void lock() {
            lock.lock();
        }

        void unlock() {
            lock.unlock();
        }
    }

    private final Node<E> head;
    private final long costNanos;

    public FineGrainedList() {
        this(0);
    }

    public FineGrainedList(long costNanos) {
        this.head = new Node<>(null);
        this.costNanos = costNanos;
    }

    private void simulateCost() {
        if (costNanos <= 0)
            return;
        long end = System.nanoTime() + costNanos;
        while (System.nanoTime() < end) {
            Thread.onSpinWait();
        }
    }

    @Override
    public boolean contains(E x) {
        if (x == null)
            throw new NullPointerException("Null elements are not allowed");
        Node<E> pred = head;
        pred.lock();
        try {
            Node<E> curr = pred.next;
            while (curr != null) {
                curr.lock();
                pred.unlock();
                pred = curr;
                curr = curr.next;
                simulateCost();
                if (x.equals(pred.item)) {
                    return true;
                }
            }
            return false;
        } finally {
            pred.unlock();
        }
    }

    @Override
    public boolean add(E x) {
        if (x == null)
            throw new NullPointerException("Null elements are not allowed");
        Node<E> pred = head;
        pred.lock();
        try {
            Node<E> curr = pred.next;
            while (curr != null) {
                curr.lock();
                pred.unlock();
                pred = curr;
                curr = curr.next;
            }
            simulateCost();
            pred.next = new Node<>(x);
            return true;
        } finally {
            pred.unlock();
        }
    }

    @Override
    public boolean remove(E x) {
        if (x == null)
            throw new NullPointerException("Null elements are not allowed");
        Node<E> pred = head;
        pred.lock();
        Node<E> curr = null;
        try {
            curr = pred.next;
            while (curr != null) {
                curr.lock();
                simulateCost();
                if (x.equals(curr.item)) {
                    pred.next = curr.next;
                    return true;
                }
                pred.unlock();
                pred = curr;
                curr = curr.next;
            }
            return false;
        } finally {
            if (curr != null) {
                curr.unlock();
            }
            pred.unlock();
        }
    }

    // Metoda pomocnicza tylko do testów (po zakończeniu operacji współbieżnych)
    public List<E> snapshot() {
        List<E> result = new ArrayList<>();
        Node<E> pred = head;
        pred.lock();
        try {
            Node<E> curr = pred.next;
            while (curr != null) {
                curr.lock();
                pred.unlock();
                pred = curr;
                curr = curr.next;
                result.add(pred.item);
            }
            return result;
        } finally {
            pred.unlock();
        }
    }
}
