package aston.menu;

import aston.file.TxtReader;
import aston.file.TxtWriter;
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

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private static final int MAX_CARS = 10_000;
    private static final Path RESULTS_PATH = Path.of("src", "aston", "file", "results.txt");

    private record SortOption(String criterion, Comparator<Car> comparator) {}

    private static final List<SortOption> SORT_OPTIONS = List.of(
            new SortOption("по мощности", new CarPowerComparator()),
            new SortOption("по модели", new CarModelComparator()),
            new SortOption("по году выпуска", new CarYearComparator()),
            new SortOption("по мощности, затем модели и году выпуска", new CarAllFieldsComparator())
    );

    private final Scanner in;
    private final PrintStream out;
    private final SortStrategy<Car> sorter = new BubbleSortStrategy<>();
    private final TxtWriter writer = new TxtWriter(RESULTS_PATH);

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
            SortOption option = chooseSortOption();
            if (option == null) return;

            sorter.sort(cars, option.comparator());
            printCars("После сортировки", cars);

            int save = readChoice("Сохранить результат в файл? 1 - Да, 2 - Нет", 2);
            if (save == 0) return;
            if (save == 1) saveResults(cars, option.criterion());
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

    private SortOption chooseSortOption() {
        for (int i = 0; i < SORT_OPTIONS.size(); i++) {
            out.println((i + 1) + ". " + SORT_OPTIONS.get(i).criterion());
        }
        int choice = readChoice("Критерий сортировки", SORT_OPTIONS.size());
        return choice == 0 ? null : SORT_OPTIONS.get(choice - 1);
    }

    private void saveResults(Car[] cars, String criterion) {
        try {
            writer.append(cars, criterion);
            out.println("Результат сохранён в " + RESULTS_PATH);
        } catch (IOException e) {
            out.println("Не удалось сохранить результат в " + RESULTS_PATH + ". Проверьте доступ к файлу.");
        }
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
