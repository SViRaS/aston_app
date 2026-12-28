package aston.file;

import aston.model.Car;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class TxtWriter {
    private final Path path;

    public TxtWriter(Path path) {
        this.path = path;
    }

    public void append(Car[] cars, String criterion) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            if (Files.size(path) > 0) {
                writer.newLine();
            }
            writer.write("Сортировка " + criterion);
            writer.newLine();
            for (Car car : cars) {
                writer.write(car.getModel() + ";" + car.getPower() + ";" + car.getYear());
                writer.newLine();
            }
        }
    }
}
