package aston.utils;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Function;

public class CollectionUtils {

    public static <T> void countOccurrences(Collection<T> collection, T target) {
        long count = countOccurrences(collection, Function.identity(), target);
        System.out.println("Элемент \"" + target + "\" встречается " + count + " раз(а)");
    }

    public static <T, V> long countOccurrences(Collection<T> collection, Function<T, V> field, V target) {
        return collection.parallelStream()
                .map(field)
                .filter(value -> Objects.equals(value, target))
                .count();
    }
}
