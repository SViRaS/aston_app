package aston.input;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Optional;
import java.util.Scanner;
import aston.model.Car;

public class CarConsoleReader implements DataInputStrategy {
    private final Scanner in;
    private final PrintStream out;

    // Конструктор для основного использования
    public CarConsoleReader() {
        this(System.in, System.out);
    }

    // Конструктор для тестирования
    public CarConsoleReader(InputStream in, PrintStream out) {
        this(new Scanner(in), out);
    }

    public CarConsoleReader(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public Integer readPower() {
        return readInt("Мощность (л. с.)", MIN_POWER, MAX_POWER);
    }

    public String readModel() {
        return readNonBlank("Модель");
    }

    public Integer readYear() {
        return readInt("Год выпуска", MIN_YEAR, MAX_YEAR);
    }

    public Optional<Car> nextCar() {
        Integer power = readPower();
        if (power == null) return Optional.empty();

        String model = readModel();
        if (model == null) return Optional.empty();

        Integer year = readYear();
        if (year == null) return Optional.empty();

        return Optional.of(new Car.Builder()
                .power(power)
                .model(model)
                .year(year)
                .build());
    }

    // Возвращает null при вводе "exit" или если ввод заканчивается. При неправильном вводе спрашивает еще раз
    private Integer readInt(String prompt, int min, int max) {
        while (true) {
            out.print(prompt + " [" + min + "-" + max + "] (exit - завершить ввод): ");
            if (!in.hasNextLine()) return null;
            String line = in.nextLine().trim();
            if (line.equalsIgnoreCase("exit")) return null;
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    out.println("Введите число от " + min + " до " + max + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                out.println("Введите целое число.");
            }
        }
    }

    private String readNonBlank(String prompt) {
        while (true) {
            out.print(prompt + " (exit - завершить ввод): ");
            if (!in.hasNextLine()) return null;
            String line = in.nextLine().strip();
            if (line.equalsIgnoreCase("exit")) return null;
            if (!line.isEmpty()) return line;
            out.println("Модель не может быть пустой.");
        }
    }

    @Override
    public Car[] read(int size) {
        Car[] result = new Car[size];
        int count = 0;
        for (int i = 0; i < size; i++) {
            Optional<Car> car = nextCar();
            if (car.isEmpty()) {
                break;
            }
            result[count] = car.get();
            count++;
        }

        // В случае отмены пользователем, вернуть меньший массив со всеми внесенными объектами
        if (count < size) {
            Car[] shorter = new Car[count];
            System.arraycopy(result, 0, shorter, 0, count);
            return shorter;
        }
        return result;
    }
}
