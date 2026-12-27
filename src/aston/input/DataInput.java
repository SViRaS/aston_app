package aston.input;

import aston.model.Car;

public class DataInput {
    private DataInputStrategy strategy;

    public DataInput(DataInputStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("strategy can't be null");
        }
        this.strategy = strategy;
    }

    public void setStrategy(DataInputStrategy strategy) {
        if (strategy == null) {
            throw new IllegalArgumentException("strategy can't be null");
        }
        this.strategy = strategy;
    }

    public Car[] read(int size) {
        if (size <= 0) {
            throw new IllegalArgumentException("size cant be less than 0");
        }
        return strategy.read(size);
    }
}
