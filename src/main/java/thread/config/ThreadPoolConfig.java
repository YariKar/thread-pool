package thread.config;

/**
 * @param corePoolSize минимальное/базовое число рабочих потоков
 * @param maxPoolSize  максимальное число потоков (для масштабирования)
 * @param threadPrefix префикс имени рабочих потоков в JVM
 */
public record ThreadPoolConfig(
        int corePoolSize,
        int maxPoolSize,
        String threadPrefix
) {
    public ThreadPoolConfig {
        if (corePoolSize <= 0) {
            throw new IllegalArgumentException("corePoolSize должен быть больше 0");
        }
        if (maxPoolSize < corePoolSize) {
            throw new IllegalArgumentException("maxPoolSize не может быть меньше corePoolSize");
        }
        if (threadPrefix == null || threadPrefix.isBlank()) {
            threadPrefix = "CustomPool-Worker";
        }
    }

    /**
     * Дефолтная конфигурация: число потоков по количеству ядер процессора.
     */
    public static ThreadPoolConfig defaultConfig() {
        int cores = Runtime.getRuntime().availableProcessors();
        return new ThreadPoolConfig(cores, cores * 2, "CustomPool-Worker");
    }
}