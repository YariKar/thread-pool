package thread.pool;

import java.util.concurrent.Semaphore;

import thread.config.ThreadPoolConfig;
import thread.queue.LockFreeQueue;


public class CustomThreadPool {

    private final ThreadPoolConfig config;
    private final WorkerThread[] workers;
    private final LockFreeQueue<Runnable> taskQueue;
    private final Semaphore availableTasks;
    private volatile boolean isShutdown;

    public CustomThreadPool(ThreadPoolConfig config) {
        this.config = config;
        this.taskQueue = new LockFreeQueue<>();
        this.availableTasks = new Semaphore(0);
        this.isShutdown = false;

        int poolSize = config.corePoolSize();
        this.workers = new WorkerThread[poolSize];

        for (int i = 0; i < poolSize; i++) {
            workers[i] = new WorkerThread(config.threadPrefix() + "-" + i);
            workers[i].start();
        }
    }


    public CustomThreadPool() {
        this(ThreadPoolConfig.defaultConfig());
    }

    public CustomThreadPool(int poolSize) {
        this(new ThreadPoolConfig(poolSize, poolSize * 2, "CustomPool-Worker"));
    }

    public void execute(Runnable task) {
        if (isShutdown) {
            throw new IllegalStateException("Пул потоков остановлен (shutdown)");
        }
        if (task == null) {
            throw new NullPointerException("Задача не может быть null");
        }

        taskQueue.enqueue(task);
        availableTasks.release(); // Сигнал семафора пробуждает поток из ожидания
    }

    public void shutdown() {
        isShutdown = true;
        // Пробуждаем все простаивающие воркеры, чтобы они увидели флаг shutdown и завершились
        availableTasks.release(workers.length);
    }

    public void awaitTermination() throws InterruptedException {
        for (WorkerThread worker : workers) {
            worker.join();
        }
    }

    public ThreadPoolConfig getConfig() {
        return config;
    }

    private class WorkerThread extends Thread {

        public WorkerThread(String name) {
            super(name);
        }

        @Override
        public void run() {
            while (true) {
                try {
                    // Ожидание сигнала задачи (поток заблокирован на уровне ОС без потребления CPU)
                    availableTasks.acquire();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }

                // Извлекаем задачу из Lock-Free очереди
                Runnable task = taskQueue.dequeue();

                if (task != null) {
                    try {
                        task.run();
                    } catch (Throwable t) {
                        // Перехват исключений внутри задачи, чтобы поток воркера не упал
                        System.err.println("Ошибка при выполнении задачи в потоке " + getName() + ": " + t.getMessage());
                    }
                } else if (isShutdown) {
                    // Задач нет и вызван shutdown — завершаем поток
                    break;
                }
            }
        }
    }
}
