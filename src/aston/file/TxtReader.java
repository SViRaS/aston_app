package aston.file;

import aston.input.DataInputStrategy;
import aston.model.Car;

import java.io.IOException;
import java.io.LineNumberReader;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class TxtReader implements DataInputStrategy {
    private final Path path;

    public TxtReader() {
        this(Path.of("src", "aston", "file", "Cars.txt"));
    }

    public TxtReader(Path path) {
        this.path = path;
    }

    @Override
    public Car[] read(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Количество автомобилей должно быть положительным.");
        }

        List<Car> cars = new ArrayList<>();
        try (LineNumberReader reader = new LineNumberReader(Files.newBufferedReader(path))) {
            String line;
            while (cars.size() < size && (line = reader.readLine()) != null) {
                if (line.isBlank()) continue;
                try {
                    cars.add(parseCar(line));
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException(path.getFileName() + ", строка "
                            + reader.getLineNumber() + ": " + e.getMessage(), e);
                }
            }
        } catch (NoSuchFileException e) {
            throw new UncheckedIOException("Файл не найден: " + path, e);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать файл " + path
                    + ". Проверьте доступ к файлу и кодировку UTF-8.", e);
        }

        if (cars.isEmpty()) {
            throw new IllegalArgumentException("В файле " + path.getFileName() + " нет записей.");
        }
        return cars.toArray(Car[]::new);
    }

    public static Car parseCar(String line) {
        String[] parts = line.split(";", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Ожидается формат модель;мощность;год.");
        }
        try {
            return new Car.Builder()
                    .model(parts[0])
                    .power(Integer.parseInt(parts[1].strip()))
                    .year(Integer.parseInt(parts[2].strip()))
                    .build();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Мощность и год должны быть целыми числами.", e);
        }
    }
}
