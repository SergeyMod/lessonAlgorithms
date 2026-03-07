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
    
    /**
     * Основной метод для запуска решения из консоли
     */
    public static int run(InputStream is) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(is));
        int result = -1;
        String line = br.readLine();
        
        int n = Integer.parseInt(line.trim()); // длина последовательности 
        
        int m = Integer.parseInt(br.readLine().trim()); // количество запросов
        
        // Читаем все запросы
        List<Query> queries = new ArrayList<>();
        for (int i = 0; i < m; i++) {
            String str = br.readLine();
            if (str.equals("-1")) break; // признак конца входных данных
            String[] parts = str.split(" ");
            int l = Integer.parseInt(parts[0]);
            int r = Integer.parseInt(parts[1]);
            String ans = parts[2];
            queries.add(new Query(l, r, ans));
        }
        
        // Находим первый противоречивый запрос
        result = findFirstContradiction(queries);
        System.out.println(result);
        
        return result;
    }
    
    /**
     * Находит индекс первого противоречивого запроса
     * @param queries список запросов (l, r, ответ)
     * @return количество первых непротиворечивых запросов (если все верны - возвращает количество запросов)
     */
    public static int findFirstContradiction(List<Query> queries) {
        // Множество для сбора всех уникальных индексов, которые нам понадобятся
        // Нам нужны индексы S[l-1] и S[r] для каждого запроса
        Set<Integer> coordsSet = new HashSet<>();
        for (Query q : queries) {
            coordsSet.add(q.l - 1); // добавляем l-1 (индекс начала в префиксных суммах)
            coordsSet.add(q.r);      // добавляем r (индекс конца в префиксных суммах)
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
            
            // Получаем сжатые индексы для переменных S[l-1] и S[r]
            int u = coordToId.get(q.l - 1);
            int v = coordToId.get(q.r);
            
            // Определяем отношение между ними:
            // relation = 0 означает S[l-1] ≡ S[r] (четное количество единиц)
            // relation = 1 означает S[l-1] ≡ S[r] + 1 (нечетное количество единиц)
            int relation = q.answer.equals("even") ? 0 : 1;
            
            // Пытаемся добавить новое отношение в DSU
            // Если добавление невозможно (противоречие с предыдущими), возвращаем количество совместимых запросов
            if (!dsu.union(u, v, relation)) {
                return i; // i запросов (с 0 по i-1) совместимы, запрос i вызывает противоречие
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