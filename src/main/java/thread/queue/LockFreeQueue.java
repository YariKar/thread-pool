package thread.queue;

import java.util.concurrent.atomic.AtomicReference;

public class LockFreeQueue<T> {

    // Указатели на голову и хвост очереди
    private final AtomicReference<Node<T>> head;
    private final AtomicReference<Node<T>> tail;

    public LockFreeQueue() {
        Node<T> dummy = new Node<>(null);
        this.head = new AtomicReference<>(dummy);
        this.tail = new AtomicReference<>(dummy);
    }

    public void enqueue(T item) {
        if (item == null) {
            throw new NullPointerException("Элемент не может быть null");
        }

        Node<T> newNode = new Node<>(item);

        while (true) {
            Node<T> currentTail = tail.get();
            Node<T> tailNext = currentTail.getNext().get();

            // Проверяем, что tail не изменился во время чтения
            if (currentTail == tail.get()) {
                if (tailNext != null) {
                    // Хвост отстал (другой поток добавил элемент, но еще не продвинул tail)
                    // Помогаем продвинуть tail дальше.
                    tail.compareAndSet(currentTail, tailNext);
                } else {
                    // Пробуем атомарно привязать новый узел к currentTail.next
                    if (currentTail.getNext().compareAndSet(null, newNode)) {
                        // Успех! Продвигаем tail на наш новый узел
                        tail.compareAndSet(currentTail, newNode);
                        return;
                    }
                }
            }
        }
    }

    public T dequeue() {
        while (true) {
            Node<T> currentHead = head.get();
            Node<T> currentTail = tail.get();
            Node<T> headNext = currentHead.getNext().get();

            // Проверяем целостность считывания
            if (currentHead == head.get()) {
                if (currentHead == currentTail) {
                    if (headNext == null) {
                        // Очередь пуста
                        return null;
                    }
                    // Хвост отстал, помогаем продвинуть tail
                    tail.compareAndSet(currentTail, headNext);
                } else {
                    if (headNext == null) {
                        continue;
                    }
                    T value = headNext.getValue();
                    // Пробуем продвинуть head на следующую позицию
                    if (head.compareAndSet(currentHead, headNext)) {
                        return value; // Элемент успешно извлечен
                    }
                }
            }
        }
    }

    public boolean isEmpty() {
        return head.get().getNext().get() == null;
    }
}
