package lesson.test;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import lesson.PerformanceMonitor;
import lesson.lesson.Lesson2;

public class TestLesson2 {
    public static void run() {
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
        testData.forEach((filePath, value) -> {
            int res = PerformanceMonitor.measure(() -> {
                List<int[]> arr = getDataLesson2(filePath);
                return Lesson2.countCommonElements(arr.get(0), arr.get(1));
            }, filePath);
            result.put(filePath, res);
        });
        result.forEach((filePath, res) -> {
            System.out.println(filePath + " " + res + " " + res.equals(testData.get(filePath)));
        });
    }    

    public static List<int[]> getDataLesson2(String filePath){
        
        List<int[]> result = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
            new InputStreamReader(new FileInputStream(filePath), StandardCharsets.UTF_8))) {
                String[] n = reader.readLine().strip().split(" ");
                int n1 = Integer.parseInt(n[0]);
                int n2 = Integer.parseInt(n[1]);

                int[] arr1 = new int[n1];
                for (int i = 0; i < n1; i++) {
                    arr1[i] = Integer.parseInt(reader.readLine());
                }
                result.add(arr1);

                // Чтение второго массива
                int[] arr2 = new int[n2];
                for (int i = 0; i < n2; i++) {
                    arr2[i] = Integer.parseInt(reader.readLine());
                }
                result.add(arr2);
        } catch (IOException e) {
            System.out.println("Проверте содержимое файла");
        }
        return result;
    }
}
