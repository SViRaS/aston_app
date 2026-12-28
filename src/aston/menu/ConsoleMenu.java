package aston.menu;

import aston.file.TxtReader;
import aston.input.CarConsoleReader;
import aston.input.CarRandomReader;
import aston.input.DataInput;
import aston.input.DataInputStrategy;
import aston.model.Car;
import aston.sorting.BubbleSortStrategy;
import aston.sorting.SortStrategy;
import aston.sorting.comparator.CarAllFieldsComparator;
import aston.sorting.comparator.CarModelComparator;
import aston.sorting.comparator.CarPowerComparator;
import aston.sorting.comparator.CarYearComparator;

import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.Comparator;
import java.util.Scanner;

public class ConsoleMenu {
    private static final int MAX_CARS = 10_000;

    private final Scanner in;
    private final PrintStream out;
    private final SortStrategy<Car> sorter = new BubbleSortStrategy<>();

    public ConsoleMenu(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void run() {
        out.println("Aston App - сортировка автомобилей");
        while (true) {
            int size = readChoice("Количество автомобилей (1-" + MAX_CARS + ")", MAX_CARS);
            if (size == 0) return;

            DataInputStrategy strategy = chooseInputStrategy();
            if (strategy == null) return;

            Car[] cars;
            try {
                cars = new DataInput(strategy).read(size);
            } catch (UncheckedIOException | IllegalArgumentException e) {
                out.println("Ошибка ввода: " + e.getMessage());
                continue;
            }
            if (cars.length == 0) continue;
            if (cars.length < size) {
                out.println("Получено автомобилей: " + cars.length + " из " + size + ".");
            }

            printCars("Исходный массив", cars);
            Comparator<Car> comparator = chooseComparator();
            if (comparator == null) return;

            sorter.sort(cars, comparator);
            printCars("После сортировки", cars);
        }
    }

    private DataInputStrategy chooseInputStrategy() {
        out.println("1. Ручной ввод");
        out.println("2. Случайная генерация");
        out.println("3. Чтение из файла Cars.txt");
        return switch (readChoice("Способ заполнения", 3)) {
            case 1 -> new CarConsoleReader(in, out);
            case 2 -> new CarRandomReader();
            case 3 -> new TxtReader();
            default -> null;
        };
    }

    private Comparator<Car> chooseComparator() {
        out.println("1. По мощности");
        out.println("2. По модели");
        out.println("3. По году выпуска");
        out.println("4. По мощности, затем модели и году выпуска");
        return switch (readChoice("Критерий сортировки", 4)) {
            case 1 -> new CarPowerComparator();
            case 2 -> new CarModelComparator();
            case 3 -> new CarYearComparator();
            case 4 -> new CarAllFieldsComparator();
            default -> null;
        };
    }

    private int readChoice(String prompt, int max) {
        while (true) {
            out.print(prompt + " (0 - выход): ");
            if (!in.hasNextLine()) return 0;
            String line = in.nextLine().strip();
            try {
                int value = Integer.parseInt(line);
                if (value >= 0 && value <= max) return value;
                out.println("Введите число от 0 до " + max + ".");
            } catch (NumberFormatException e) {
                out.println("Введите целое число.");
            }
        }
    }

    private void printCars(String title, Car[] cars) {
        out.println(title);
        for (Car car : cars) {
            out.println(car);
        }
        out.println();
    }
}
