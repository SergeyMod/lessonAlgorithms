package lesson;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import lesson.test.*;

public class App {
    public static void main(String[] args) throws Exception {
        // Lesson2.run();
        // Lesson8.run();
        // Lesson22.run();
        // Сохраняем оригинальный System.out
        PrintStream originalOut = System.out;

        // Создаем поток для перехвата вывода
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PrintStream testOut = new PrintStream(baos);
        
        // Перенаправляем System.out
        // System.setOut(testOut);

        // TestLesson2.run();
        // TestLesson8.run();
        
        // System.setOut(originalOut);
        // TestLesson8.run();
        TestLesson22.run();


    }

}
