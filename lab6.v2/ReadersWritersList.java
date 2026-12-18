import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class ReadersWritersList<E> implements ConcurrentList<E> {

    private static class Node<E> {
        E item;
        Node<E> next;

        Node(E item) {
            this.item = item;
            this.next = null;
        }
    }

    private final Lock lock = new ReentrantLock();
    private final Condition canRead = lock.newCondition();
    private final Condition canWrite = lock.newCondition();

    private int readers = 0;
    private int waitingWriters = 0;
    private boolean writing = false;

    private final Node<E> head;
    private final long costNanos;

    public ReadersWritersList() {
        this(0);
    }

    public ReadersWritersList(long costNanos) {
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

    private void lockRead() {
        lock.lock();
        try {
            while (writing || waitingWriters > 0) {
                canRead.awaitUninterruptibly();
            }
            readers++;
        } finally {
            lock.unlock();
        }
    }

    private void unlockRead() {
        lock.lock();
        try {
            readers--;
            if (readers == 0) {
                canWrite.signal();
            }
        } finally {
            lock.unlock();
        }
    }

    private void lockWrite() {
        lock.lock();
        try {
            waitingWriters++;
            try {
                while (writing || readers > 0) {
                    canWrite.awaitUninterruptibly();
                }
                writing = true;
            } finally {
                waitingWriters--;
            }
        } finally {
            lock.unlock();
        }
    }

    private void unlockWrite() {
        lock.lock();
        try {
            writing = false;
            if (waitingWriters > 0) {
                canWrite.signal();
            } else {
                canRead.signalAll();
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public boolean contains(E o) {
        if (o == null)
            throw new NullPointerException("Null elements are not allowed");
        lockRead();
        try {
            Node<E> curr = head.next;
            while (curr != null) {
                simulateCost();
                if (o.equals(curr.item)) {
                    return true;
                }
                curr = curr.next;
            }
            return false;
        } finally {
            unlockRead();
        }
    }

    @Override
    public boolean add(E o) {
        if (o == null)
            throw new NullPointerException("Null elements are not allowed");
        lockWrite();
        try {
            Node<E> pred = head;
            while (pred.next != null) {
                pred = pred.next;
            }
            simulateCost();
            pred.next = new Node<>(o);
            return true;
        } finally {
            unlockWrite();
        }
    }

    @Override
    public boolean remove(E o) {
        if (o == null)
            throw new NullPointerException("Null elements are not allowed");
        lockWrite();
        try {
            Node<E> pred = head;
            Node<E> curr = head.next;
            while (curr != null) {
                simulateCost();
                if (o.equals(curr.item)) {
                    pred.next = curr.next;
                    return true;
                }
                pred = curr;
                curr = curr.next;
            }
            return false;
        } finally {
            unlockWrite();
        }
    }
}