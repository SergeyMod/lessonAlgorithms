package lesson;

import java.util.function.Supplier;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;


public class PerformanceMonitor {
    
    public static <T> T measure(Supplier<T> task) {
        return measure(task, "Method");
    }
    
    public static <T> T measure(Supplier<T> task, String name) {
        return measure(task, name, 1);
    }
    
    public static <T> T measure(Supplier<T> task, String name, int iterations) {
        if (iterations <= 0) {
            throw new IllegalArgumentException("iterations must be positive");
        }
        
        // Прогрев JVM
        for (int i = 0; i < 3; i++) {
            task.get();
        }
        
        // Принудительная сборка мусора
        // System.gc();
        // System.gc();
        // try {
        //     Thread.sleep(100);
        // } catch (InterruptedException ignored) {}
        
        
        long memBefore = getUsedHeapMemory();
        long timeStart = System.nanoTime();
        
        T result = null;
        for (int i = 0; i < iterations; i++) {
            result = task.get();
        }

        long timeEnd = System.nanoTime();
        
        // Принудительная сборка мусора
        // System.gc();
        // try {
        //     Thread.sleep(100);
        // } catch (InterruptedException ignored) {}
        long memAfter = getUsedHeapMemory();
        
        long avgTime = (timeEnd - timeStart) / iterations;
        long memoryUsed = Math.max(0, memAfter - memBefore);
        
        System.out.println("[" + name + "] " + 
                          (iterations > 1 ? "(" + iterations + " итераций) " : ""));
        System.out.println("Среднее время: " + formatTime(avgTime));
        System.out.println("Память: " + formatMemory(memoryUsed));
        return result;
    }

    private static String formatTime(long nanos) {
        double millis = nanos / 1_000_000.0;
        
        if (millis < 1000) {
            return String.format("%.2f мс", millis);
        }
        
        double seconds = millis / 1000.0;
        if (seconds < 60) {
            return String.format("%.2f сек", seconds);
        }
        
        double minutes = seconds / 60.0;
        if (minutes < 60) {
            int mins = (int) minutes;
            int secs = (int) (seconds % 60);
            return String.format("%d мин %d сек", mins, secs);
        }
        
        double hours = minutes / 60.0;
        int hrs = (int) hours;
        int mins = (int) (minutes % 60);
        int secs = (int) (seconds % 60);
        return String.format("%d ч %d мин %d сек", hrs, mins, secs);
    }

    private static String formatMemory(long bytes) {
        if (bytes < 1024) return bytes + " Б";
        if (bytes < 1024 * 1024) return String.format("%.2f КБ", bytes / 1024.0);
        if (bytes < 1024 * 1024 * 1024) return String.format("%.2f МБ", bytes / (1024.0 * 1024.0));
        return String.format("%.2f ГБ", bytes / (1024.0 * 1024.0 * 1024));
    }
    private static final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

    private static long getUsedHeapMemory() {
        MemoryUsage usage = memoryBean.getHeapMemoryUsage();
        return usage.getUsed(); // Более точный показатель использованной heap-памяти
    }
}