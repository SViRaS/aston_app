package aston.input;

import aston.model.Car;

public interface DataInputStrategy {
    int MIN_POWER = Car.MIN_POWER;
    int MAX_POWER = Car.MAX_POWER;
    int MIN_YEAR = Car.MIN_YEAR;
    int MAX_YEAR = Car.MAX_YEAR;

    Car[] read(int size);
}
