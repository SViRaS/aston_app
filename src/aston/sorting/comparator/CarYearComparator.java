package aston.sorting.comparator;

import aston.model.Car;
import java.util.Comparator;

public class CarYearComparator implements Comparator<Car> {
    @Override
    public int compare(Car c1, Car c2) {
        return Integer.compare(c1.getYear(), c2.getYear());
    }
}
