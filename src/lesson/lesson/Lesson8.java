package lesson.lesson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Lesson8 {
    public static List<String> run() throws IOException {
        return run(System.in);
    }

    public static List<String> run(InputStream is) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        
        // Читаем N
        int N = Integer.parseInt(reader.readLine().trim());
        
        // Читаем k
        int k = Integer.parseInt(reader.readLine().trim());
        
        // Читаем приоритет полей
        String[] priorityLine = reader.readLine().trim().split(" ");
        int[] priority = new int[k];
        for (int i = 0; i < k; i++) {
            priority[i] = Integer.parseInt(priorityLine[i]) - 1; // переводим в 0-индексацию
        }
        
        // Создаем список записей
        List<Record> records = new ArrayList<>();
        
        // Читаем N записей
        for (int i = 0; i < N; i++) {
            String[] parts = reader.readLine().trim().split(" ");
            String name = parts[0];
            int[] values = new int[k];
            for (int j = 0; j < k; j++) {
                values[j] = Integer.parseInt(parts[j + 1]);
            }
            records.add(new Record(name, values));
        }

        //Сортируем записи
        List<String> sortedNames = sortRecords(records, priority);
        // Выводим результат
        for (String name : sortedNames) {
            System.out.println(name);
        }
        return sortedNames;
    }

    public static List<String> sortRecords(List<Record> records, int[] priority) {
        
        // Сортируем записи
        records.sort((r1, r2) -> {
            for (int p : priority) {
                if (r1.values[p] != r2.values[p]) {
                    // Сортировка по невозрастанию (большие значения первыми)
                    return Integer.compare(r2.values[p], r1.values[p]);
                }
            }
            return 0; // все поля равны
        });
        
        return records.stream()
            .map(i -> i.getName())
            .toList();
    }

    public static class Record {
        String name;
        int[] values;

        public String getName() {return name;}
        
        public Record(String name, int[] values) {
            this.name = name;
            this.values = values;
        }
    }
}