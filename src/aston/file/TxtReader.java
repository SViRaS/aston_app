package aston.input;

import aston.model.Car;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;

public class TxtReader implements DataInputStrategy {

    @Override
    public Car[] read(int size) {
        try {
            String path = "Cars.txt";
            Stream<String> stream = Files.lines(Path.of(path));
            if (stream.count() > size) {
                stream = stream.limit(size);
            }
            return stream.filter(line -> !line.isBlank())
                    .map(TxtReader::parseCar).toArray(Car[]::new);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Car parseCar(String line) {
        String[] parts = line.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Car class requires 3 attributes");
        }
        String name = parts[0];
        int power = Integer.parseInt(parts[1]);
        if (power <= 0) {
            throw new IllegalArgumentException("Power cannot be less than 0");
        }
        int year = Integer.parseInt(parts[2]);
        if (year <= 1886 ) {
            throw new IllegalArgumentException("Year cannot be less than 1886 ");
        }
        return new Car.Builder()
                .model(name)
                .power(power)
                .year(year)
                .build();
    }
}
