package thread.queue;

import java.util.concurrent.atomic.AtomicReference;

public class Node<T> {

    // Полезная нагрузка
    private final T value;

    // Атомарная ссылка на следующий узел в списке
    private final AtomicReference<Node<T>> next;

    /**
     @param value значение, может быть null для dummy-узла
     */
    public Node(T value) {
        this.value = value;
        this.next = new AtomicReference<>(null);
    }

    public T getValue() {
        return value;
    }

    public AtomicReference<Node<T>> getNext() {
        return next;
    }
}
