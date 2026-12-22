package aston.input;

import aston.model.Car;

public interface DataInputStrategy {
    Car[] read(int size);
}
