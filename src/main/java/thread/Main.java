package thread;

import java.util.concurrent.CountDownLatch;

import thread.config.ThreadPoolConfig;
import thread.pool.CustomThreadPool;

public class Main {

    private static final int TOTAL_TASKS = 1_000_000;

    public static void main(String[] args) throws InterruptedException {
        System.out.println("Запуск нагрузочного теста CustomThreadPool");

        int availableCores = Runtime.getRuntime().availableProcessors();
        System.out.println("Доступно ядер процессора: " + availableCores);

        ThreadPoolConfig config = new ThreadPoolConfig(availableCores, availableCores * 2, "Worker");
        CustomThreadPool pool = new CustomThreadPool(config);

        CountDownLatch latch = new CountDownLatch(TOTAL_TASKS);

        System.out.printf("Планирование %,d задач в пул потоков %n", TOTAL_TASKS);
        long startTime = System.currentTimeMillis();

        for (int i = 0; i < TOTAL_TASKS; i++) {
            pool.execute(doPayload(latch));
        }

        // Ждем выполнения всех 1 000 000 задач
        latch.await();

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.printf("%,d задач успешно выполнены!%n", TOTAL_TASKS);
        System.out.printf("Время выполнения: %d мс (%.3f сек)%n", duration, (double) duration / 1000.0);
        System.out.printf("Пропускная способность: %,.0f задач/сек%n", (TOTAL_TASKS / ((double) duration / 1000.0)));

        pool.shutdown();
        pool.awaitTermination();
        System.out.println("Тест завершен успешно.");
    }

    private static Runnable doPayload(CountDownLatch latch) {
        return () -> {
            try {
                // Имитация вычислений / полезной нагрузки
                double result = 0.0;
                for (int i = 0; i < 50; i++) {
                    result += Math.sin(i) * Math.cos(i);
                }
                // Защита от JIT-оптимизации (Dead Code Elimination)
                if (result == Double.MAX_VALUE) {
                    System.out.println(result);
                }
            } finally {
                // Сигнализируем о завершении задачи в любом случае
                latch.countDown();
            }
        };
    }
}
