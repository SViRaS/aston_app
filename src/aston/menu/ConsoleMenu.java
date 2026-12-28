package aston.menu;

import aston.file.TxtReader;
import aston.file.TxtWriter;
import aston.input.CarConsoleReader;
import aston.input.CarRandomReader;
import aston.input.DataInput;
import aston.input.DataInputStrategy;
import aston.model.Car;
import aston.sorting.BubbleSortStrategy;
import aston.sorting.EvenFieldSortStrategy;
import aston.sorting.SortStrategy;
import aston.sorting.comparator.CarAllFieldsComparator;
import aston.sorting.comparator.CarModelComparator;
import aston.sorting.comparator.CarPowerComparator;
import aston.sorting.comparator.CarYearComparator;
import aston.utils.CollectionUtils;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.function.Function;

public class ConsoleMenu {
    private static final int MAX_CARS = 10_000;
    private static final Path RESULTS_PATH = Path.of("src", "aston", "file", "results.txt");

    private record SortOption(String criterion, SortStrategy<Car> strategy, Comparator<Car> comparator) {}

    private static final int COUNT_OPTION = 5;
    private static final SortStrategy<Car> BUBBLE_SORT = new BubbleSortStrategy<>();
    private static final Map<Integer, SortOption> SORT_OPTIONS = Map.of(
            1, new SortOption("по мощности", BUBBLE_SORT, new CarPowerComparator()),
            2, new SortOption("по модели", BUBBLE_SORT, new CarModelComparator()),
            3, new SortOption("по году выпуска", BUBBLE_SORT, new CarYearComparator()),
            4, new SortOption("по мощности, затем модели и году выпуска", BUBBLE_SORT, new CarAllFieldsComparator()),
            6, new SortOption("по чётным значениям мощности",
                    new EvenFieldSortStrategy<>(BUBBLE_SORT, Car::getPower), new CarPowerComparator()),
            7, new SortOption("по чётным годам выпуска",
                    new EvenFieldSortStrategy<>(BUBBLE_SORT, Car::getYear), new CarYearComparator())
    );

    private final Scanner in;
    private final PrintStream out;
    private final CarConsoleReader consoleReader;
    private final TxtWriter writer = new TxtWriter(RESULTS_PATH);

    public ConsoleMenu(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
        this.consoleReader = new CarConsoleReader(in, out);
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
            int action = chooseAction();
            while (action == COUNT_OPTION) {
                int field = chooseCountField();
                if (field == 0) return;
                countOccurrences(Arrays.asList(cars), field);
                action = chooseAction();
            }
            if (action == 0) return;

            SortOption option = SORT_OPTIONS.get(action);
            option.strategy().sort(cars, option.comparator());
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
            case 1 -> consoleReader;
            case 2 -> new CarRandomReader();
            case 3 -> new TxtReader();
            default -> null;
        };
    }

    private int chooseAction() {
        int lastOption = SORT_OPTIONS.size() + 1;
        for (int i = 1; i <= lastOption; i++) {
            String label = i == COUNT_OPTION
                    ? "Подсчитать совпадения"
                    : "Сортировка " + SORT_OPTIONS.get(i).criterion();
            out.println(i + ". " + label);
        }
        return readChoice("Выберите действие", lastOption);
    }

    private int chooseCountField() {
        out.println("1. Мощность");
        out.println("2. Модель (с учётом регистра)");
        out.println("3. Год выпуска");
        out.println("4. Все поля автомобиля");
        return readChoice("Что сравнивать?", 4);
    }

    private void countOccurrences(List<Car> cars, int field) {
        switch (field) {
            case 1 -> showCount(cars, Car::getPower, consoleReader.readPower());
            case 2 -> showCount(cars, Car::getModel, consoleReader.readModel());
            case 3 -> showCount(cars, Car::getYear, consoleReader.readYear());
            case 4 -> consoleReader.nextCar().ifPresent(car -> showCount(cars, Function.identity(), car));
        }
    }

    private <T> void showCount(List<Car> cars, Function<Car, T> field, T target) {
        if (target == null) return;
        long count = CollectionUtils.countOccurrences(cars, field, target);
        out.println("Количество совпадений: " + count);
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
