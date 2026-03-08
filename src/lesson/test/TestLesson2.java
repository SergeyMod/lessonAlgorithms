package lesson.test;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Map;

import lesson.PerformanceMonitor;
import lesson.lesson.Lesson2;

public class TestLesson2 {
    public static void run() throws IOException {
        Map<String, Integer> testData = Map.of(
            "src/lesson/test/data/lesson2/data1.txt", 2,
            "src/lesson/test/data/lesson2/data2.txt", 4,
            "src/lesson/test/data/lesson2/data3.txt", 0,
            "src/lesson/test/data/lesson2/data4.txt", 0,
            "src/lesson/test/data/lesson2/data5.txt", 5,
            "src/lesson/test/data/lesson2/data6.txt", 0,
            "src/lesson/test/data/lesson2/data7.txt", 5,
            "src/lesson/test/data/lesson2/data8.txt", 3,
            "src/lesson/test/data/lesson2/data9.txt", 3,
            "src/lesson/test/data/lesson2/data10.txt", 0
        );
        Map<String, Integer> result = new java.util.HashMap<>();
        testData.forEach((filePath, value)  -> {
            int res = PerformanceMonitor.measure(() -> {
                try {
                    return Lesson2.run(new FileInputStream(filePath));
                } catch (IOException e) {
                    System.out.println("Проверте содержимое файла");
                    return -1;
                }
            }, filePath);
            result.put(filePath, res);
        });
        result.forEach((filePath, res) -> {
            System.out.println(filePath + " " + res + " " + res.equals(testData.get(filePath)));
        });
    }    
}
