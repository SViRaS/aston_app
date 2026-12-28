package aston.input;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.IntStream;

import aston.model.Car;

public class CarRandomReader implements DataInputStrategy {
    private static final List<String> MODELS = List.of("Civic", "Corolla", "Mustang", "Camry", "Impreza");
    private static final int MAX_POWER = 1000;

    private final Random random;

    public CarRandomReader() {
        this(new Random());
    }

    public CarRandomReader(Random random) {
        this.random = random;
    }

    public Optional<Car> nextCar() {
        int power = MIN_POWER + random.nextInt(MAX_POWER - MIN_POWER + 1);
        String model = MODELS.get(random.nextInt(MODELS.size()));
        int year = MIN_YEAR + random.nextInt(MAX_YEAR - MIN_YEAR + 1);

        return Optional.of(new Car.Builder()
                .power(power)
                .model(model)
                .year(year)
                .build());
    }

    @Override
    public Car[] read(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("Количество автомобилей должно быть положительным.");
        }

        return IntStream.range(0, size)
                .mapToObj(i -> nextCar().orElseThrow())
                .toArray(Car[]::new);
    }
}
