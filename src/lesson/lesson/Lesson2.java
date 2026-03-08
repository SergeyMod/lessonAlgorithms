package lesson.lesson;
import java.io.InputStream;
import java.util.Scanner;

public class Lesson2 {
    public static int run() {
        return run(System.in);
    }

    public static int run(InputStream is) {
        Scanner scanner = new Scanner(is);
        
        // Чтение размеров массивов
        int n1 = scanner.nextInt();
        int n2 = scanner.nextInt();
        
        // Чтение первого массива
        int[] arr1 = new int[n1];
        for (int i = 0; i < n1; i++) {
            arr1[i] = scanner.nextInt();
        }
        
        // Чтение второго массива
        int[] arr2 = new int[n2];
        for (int i = 0; i < n2; i++) {
            arr2[i] = scanner.nextInt();
        }
        scanner.close();
        
        // Подсчёт общих элементов
        int count = countCommonElements(arr1, arr2);
        System.out.println(count);
        return count;
    }

    public static int countCommonElements(int[] arr1, int[] arr2) {
        int i = 0;  // указатель на первый массив
        int j = 0;  // указатель на второй массив
        int count = 0;
        
        while (i < arr1.length && j < arr2.length) {
            if (arr1[i] == arr2[j]) {
                // Элементы равны - нашли общий
                count++;
                i++;
                j++;
            } else if (arr1[i] < arr2[j]) {
                // Элемент в первом массиве меньше - двигаем первый указатель
                i++;
            } else {
                // Элемент во втором массиве меньше - двигаем второй указатель
                j++;
            }
        }
        return count;
    }
    
}
