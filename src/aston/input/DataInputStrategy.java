package aston.input;

import aston.model.Car;

public interface DataInputStrategy {
    static final int MIN_POWER = 1;
    static final int MIN_YEAR = 1886;
    static final int MAX_YEAR = java.time.Year.now().getValue() + 1;

    Car[] read(int size);
}
