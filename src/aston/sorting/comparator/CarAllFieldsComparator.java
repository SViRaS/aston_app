package aston.sorting.comparator;

import aston.model.Car;
import java.util.Comparator;

public class CarAllFieldsComparator implements Comparator<Car> {
    @Override
    public int compare(Car c1, Car c2) {
        int powerCompare = Integer.compare(c1.getPower(), c2.getPower());
        if (powerCompare != 0) {
            return powerCompare;
        }

        int modelCompare = c1.getModel().compareToIgnoreCase(c2.getModel());
        if (modelCompare != 0) {
            return modelCompare;
        }

        return Integer.compare(c1.getYear(), c2.getYear());
    }
}
