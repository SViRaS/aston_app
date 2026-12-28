package aston.model;

import java.time.Year;
import java.util.Objects;

public final class Car {
    public static final int MIN_POWER = 1;
    public static final int MAX_POWER = 1000;
    public static final int MIN_YEAR = 1999;
    public static final int MAX_YEAR = Year.now().getValue() + 1;

    private final String model;
    private final int power;
    private final int year;

    private Car(Builder builder) {
        this.model = builder.model.strip();
        this.power = builder.power;
        this.year = builder.year;
    }

    public String getModel() {
        return model;
    }

    public int getPower() {
        return power;
    }

    public int getYear() {
        return year;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof Car car)) return false;
        return power == car.power && year == car.year && model.equals(car.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(model, power, year);
    }

    @Override
    public String toString() {
        return model + " - " + power + " л. с., " + year + " г.";
    }

    public static final class Builder {
        private String model;
        private int power;
        private int year;

        public Builder model(String model) {
            this.model = model;
            return this;
        }

        public Builder power(int power) {
            this.power = power;
            return this;
        }

        public Builder year(int year) {
            this.year = year;
            return this;
        }

        public Car build() {
            if (model == null || model.isBlank()) {
                throw new IllegalArgumentException("Модель не может быть пустой.");
            }
            if (power < MIN_POWER || power > MAX_POWER) {
                throw new IllegalArgumentException("Мощность должна быть от " + MIN_POWER + " до " + MAX_POWER + " л. с.");
            }
            if (year < MIN_YEAR || year > MAX_YEAR) {
                throw new IllegalArgumentException("Год выпуска должен быть от " + MIN_YEAR + " до " + MAX_YEAR + ".");
            }
            return new Car(this);
        }
    }
}
