package aston.sorting;

import java.util.Arrays;
import java.util.Comparator;
import java.util.function.ToIntFunction;

public class EvenFieldSortStrategy<T> implements SortStrategy<T> {

    private final SortStrategy<T> baseStrategy;
    private final ToIntFunction<T> fieldExtractor;

    public EvenFieldSortStrategy(SortStrategy<T> baseStrategy, ToIntFunction<T> fieldExtractor) {
        this.baseStrategy = baseStrategy;
        this.fieldExtractor = fieldExtractor;
    }

    @Override
    public void sort(T[] array, Comparator<T> comparator) {
        if (array == null || array.length < 2) {
            return;
        }

        int evenCount = 0;
        for (T item : array) {
            if (item != null && fieldExtractor.applyAsInt(item) % 2 == 0) {
                evenCount++;
            }
        }

        if (evenCount < 2) {
            return;
        }

        T[] evenItems = Arrays.copyOf(array, evenCount);
        int index = 0;
        for (T item : array) {
            if (item != null && fieldExtractor.applyAsInt(item) % 2 == 0) {
                evenItems[index++] = item;
            }
        }

        baseStrategy.sort(evenItems, Comparator.comparingInt(fieldExtractor));

        int evenIndex = 0;
        for (int i = 0; i < array.length; i++) {
            if (array[i] != null && fieldExtractor.applyAsInt(array[i]) % 2 == 0) {
                array[i] = evenItems[evenIndex++];
            }
        }
    }
}
