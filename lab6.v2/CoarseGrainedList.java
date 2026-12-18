import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class CoarseGrainedList<E> implements ConcurrentList<E> {

    private static class Node<E> {
        E item;
        Node<E> next;

        Node(E item) {
            this.item = item;
            this.next = null;
        }
    }

    private final Lock lock = new ReentrantLock();
    private final Node<E> head;
    private final long costNanos;

    public CoarseGrainedList() {
        this(0);
    }

    public CoarseGrainedList(long costNanos) {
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
        lock.lock();
        try {
            Node<E> curr = head.next;
            while (curr != null) {
                simulateCost();
                if (x.equals(curr.item)) {
                    return true;
                }
                curr = curr.next;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean add(E x) {
        if (x == null)
            throw new NullPointerException("Null elements are not allowed");
        lock.lock();
        try {
            Node<E> pred = head;
            while (pred.next != null) {
                pred = pred.next;
            }
            simulateCost();
            pred.next = new Node<>(x);
            return true;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean remove(E x) {
        if (x == null)
            throw new NullPointerException("Null elements are not allowed");
        lock.lock();
        try {
            Node<E> pred = head;
            Node<E> curr = head.next;
            while (curr != null) {
                simulateCost();
                if (x.equals(curr.item)) {
                    pred.next = curr.next;
                    return true;
                }
                pred = curr;
                curr = curr.next;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    // Metoda pomocnicza tylko do testów (po zakończeniu operacji współbieżnych)
    public List<E> snapshot() {
        lock.lock();
        try {
            List<E> result = new ArrayList<>();
            Node<E> curr = head.next;
            while (curr != null) {
                result.add(curr.item);
                curr = curr.next;
            }
            return result;
        } finally {
            lock.unlock();
        }
    }
}
