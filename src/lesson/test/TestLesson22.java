package lesson.test;

import java.io.FileInputStream;
import java.util.HashMap;
import java.util.Map;

import lesson.PerformanceMonitor;
import lesson.lesson.Lesson22;

public class TestLesson22 {
    public static void run() {
        Map<String, Integer> testData = Map.of(
            "src/lesson/test/data/lesson22/data1.txt", 3,
            "src/lesson/test/data/lesson22/data2.txt", 4,
            "src/lesson/test/data/lesson22/data3.txt", 4,
            "src/lesson/test/data/lesson22/data4.txt", 1,
            "src/lesson/test/data/lesson22/data5.txt", 4,
            "src/lesson/test/data/lesson22/data6.txt", 3,
            "src/lesson/test/data/lesson22/data7.txt", 999,
            "src/lesson/test/data/lesson22/data8.txt", 5,
            "src/lesson/test/data/lesson22/data9.txt", 3,
            "src/lesson/test/data/lesson22/data10.txt", 6
        );
        Map<String, Integer> result = new HashMap<>();
        testData.forEach((filePath, result_) -> {
            PerformanceMonitor.measure(() -> {
                try {
                    result.put(filePath, Lesson22.run(new FileInputStream(filePath)));
                    
                } catch (Exception e) {System.out.println(e);}
                return null;
            }, filePath);
        });
        result.forEach((filePath, res) -> {
            System.out.println(filePath + " " + res + " = " + testData.get(filePath) + " " + (res.equals(testData.get(filePath))));
        });
    }
}
