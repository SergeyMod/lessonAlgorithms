package lesson.lesson;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Lesson22 {

    public static int run() throws IOException {
        return run(System.in);
    }
    
    /**
     * Основной метод для запуска решения из консоли
     */
    public static int run(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        int lastResult = -1;

        // Вход может содержать несколько тестов; заканчивается строкой с -1
        while (true) {
            String line = br.readLine();
            if (line == null) break;
            line = line.trim();
            if (line.isEmpty()) continue;
            int n = Integer.parseInt(line);
            if (n == -1) break;

            String mLine = br.readLine();
            if (mLine == null) break;
            int m = Integer.parseInt(mLine.trim());

            // Читаем все запросы
            List<Query> queries = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                String str = br.readLine();
                if (str == null) break;
                str = str.trim();
                if (str.equals("-1")) {
                    // Конец входных данных
                    break;
                }
                String[] parts = str.split("\\s+");
                int l = Integer.parseInt(parts[0]);
                int r = Integer.parseInt(parts[1]);
                String ans = parts[2];
                queries.add(new Query(l, r, ans));
            }

            // Находим первый противоречивый запрос
            lastResult = findFirstContradiction(queries, n);
        }
        System.out.println(lastResult);
        return lastResult;
    }
    
    /**
     * Находит индекс первого противоречивого запроса
     * @param queries список запросов (l, r, ответ)
     * @return количество первых непротиворечивых запросов (если все верны - возвращает количество запросов)
     */
    public static int findFirstContradiction(List<Query> queries, int n) {
        // Коллекция уникальных индексов из запросов плюс все индексы суммы префиксов
        Set<Integer> coordsSet = new HashSet<>();
        
        // Всегда добавляем S[0]
        coordsSet.add(0);
        
        // Добавляем все индексы от 0 до n (если они достаточно малы).
        // Это гарантирует, что у нас есть полная цепочка префиксных сумм для транзитивности
        if (n <= 50000) {
            for (int i = 0; i <= n; i++) {
                coordsSet.add(i);
            }
        } else {
            // Для больших n просто добавьте конечные точки запроса
            for (Query q : queries) {
                coordsSet.add(q.l - 1);
                coordsSet.add(q.r);
            }
        }
        
        // Сжатие координат - преобразуем большие числа (до 10^9) в индексы от 0 до K-1
        List<Integer> coordsList = new ArrayList<>(coordsSet);
        Collections.sort(coordsList); // сортируем для однозначного отображения
        
        // Создаем словарь для быстрого преобразования исходного индекса в сжатый
        Map<Integer, Integer> coordToId = new HashMap<>();
        for (int i = 0; i < coordsList.size(); i++) {
            coordToId.put(coordsList.get(i), i);
        }
        
        // Создаем DSU для работы с четностью связей между переменными
        DSU dsu = new DSU(coordsList.size());
        
        // Обрабатываем запросы по порядку
        for (int i = 0; i < queries.size(); i++) {
            Query q = queries.get(i);
            
            // Получяем сжатые индексы для S[l-1] и S[r]
            int u = coordToId.get(q.l - 1);
            int v = coordToId.get(q.r);
            
            // Определяем отношение:
            // relation = 0 means S[l-1] ≡ S[r] (четное количество единиц)
            // relation = 1 means S[l-1] ≡ S[r] + 1 (нечетное количество единиц)
            int relation = q.answer.equals("even") ? 0 : 1;
            
            // Попробуем добавить новое отношение к DSU
            // Если это невозможно (противоречие с предыдущим), верните количество согласованных запросов
            if (!dsu.union(u, v, relation)) {
                return i; // i запросы согласованы (индексы от 0 до i-1), запрос i вызывает противоречие
            }
        }
        
        // Если все запросы обработаны без противоречий, возвращаем их количество
        return queries.size();
    }
    
    /**
     * Структура для системы непересекающихся множеств с поддержкой четности связей
     * Каждый элемент хранит свою четность относительно корня множества
     */
    static class DSU {
        int[] parent;        // родитель элемента в DSU
        int[] rank;          // ранг для оптимизации объединения
        int[] xorToParent;   // четность относительно родителя (0 - одинаковые, 1 - разные)
        
        /**
         * Конструктор DSU для заданного количества элементов
         */
        DSU(int n) {
            parent = new int[n];
            rank = new int[n];
            xorToParent = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;      // каждый элемент - корень своего множества
                xorToParent[i] = 0; // четность относительно себя = 0
            }
        }
        
        /**
         * Поиск корня множества с одновременным сжатием пути
         */
        int find(int x) {
            if (parent[x] != x) {
                int originalParent = parent[x];
                parent[x] = find(parent[x]); // сначала находим корень
                xorToParent[x] ^= xorToParent[originalParent]; // XOR до старого родителя XOR XOR от родителя до корня
            }
            return parent[x];
        }

        /**
         * Метод для получения XOR от элемента до корня
         */
        int getXor(int x) {
            find(x); // гарантируем актуальность xorToParent
            return xorToParent[x];
        }

        /**
         * Объединение двух множеств с заданным отношением
         */
        boolean union(int x, int y, int relation) {
            int rootX = find(x);
            int rootY = find(y);
            int xorX = xorToParent[x];
            int xorY = xorToParent[y];
            
            if (rootX == rootY) {
                // Проверяем согласованность
                return (xorX ^ xorY) == relation;
            }
            
            // Объединение
            if (rank[rootX] < rank[rootY]) {
                parent[rootX] = rootY;
                xorToParent[rootX] = xorX ^ xorY ^ relation;
            } else {
                parent[rootY] = rootX;
                xorToParent[rootY] = xorX ^ xorY ^ relation;
                if (rank[rootX] == rank[rootY]) {
                    rank[rootX]++;
                }
            }
            return true;
        }
    }
    
    /**
     * Класс для хранения запроса
     */
    static class Query {
        int l;          // левая граница отрезка (1-индексация)
        int r;          // правая граница отрезка (1-индексация)
        String answer;  // ответ: "even" или "odd"
        
        /**
         * Конструктор запроса
         * @param l левая граница
         * @param r правая граница
         * @param answer ответ о четности
         */
        Query(int l, int r, String answer) {
            this.l = l;
            this.r = r;
            this.answer = answer;
        }
    }
}