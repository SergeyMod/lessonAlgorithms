package lesson.test;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lesson.PerformanceMonitor;
import lesson.lesson.Lesson8;
import lesson.lesson.Lesson8.Record;;

public class TestLesson8 {
    public static void run() {
        Map<String, List<String>> testData = Map.of(
            "src/lesson/test/data/lesson8/data1.txt", List.of("B", "A", "C"),
            "src/lesson/test/data/lesson8/data2.txt", List.of("Петр", "Анна", "Иван", "Федор"),
            "src/lesson/test/data/lesson8/data3.txt", List.of("Obj1", "Obj4", "Obj3", "Obj2", "Obj5"),
            "src/lesson/test/data/lesson8/data4.txt", List.of("СреднееИмя", "ОченьДлинноеИмя123", "КороткоеИмя", "Тест"),
            "src/lesson/test/data/lesson8/data5.txt", List.of("A", "C", "B"),
            "src/lesson/test/data/lesson8/data6.txt", List.of("Apple", "Cherry", "Date", "Banana"),
            "src/lesson/test/data/lesson8/data7.txt", List.of("SingleRecord"),
            "src/lesson/test/data/lesson8/data8.txt", List.of("X", "Y", "Z"),
            "src/lesson/test/data/lesson8/data9.txt", List.of("Item1", "Item2", "Item3", "Item4", "Item5", "Item6"),
            "src/lesson/test/data/lesson8/data10.txt", List.of("First", "Third", "Second")
        );
        Map<String, List<Boolean>> result = new HashMap<>();
        testData.forEach((filePath, valueList) -> {
            result.put(filePath, new ArrayList<Boolean>());
            PerformanceMonitor.measure(() -> {
                try {
                    List<String> resultList = Lesson8.run(new FileInputStream(filePath));
                    if (resultList.size() == valueList.size()) {
                        for (int i = 0; i< resultList.size(); i++) {
                            result.get(filePath).add(resultList.get(i).equals(valueList.get(i)));
                        }
                    } else result.get(filePath).add( false);
                } catch (IOException e) {
                    System.out.println("Проверте содержимое файла");
                }
                return true;
            }, filePath);
        });
        result.forEach((name, valueList) -> {
            System.out.print(name + " " + testData.get(name) + " -> ");
            System.out.println(!valueList.contains(false));
        });
    }
}
