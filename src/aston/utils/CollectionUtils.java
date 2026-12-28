package aston.utils;

import java.util.Collection;
import java.util.Objects;

public class CollectionUtils {

    public static <T> void countOccurrences(Collection<T> collection, T target) {
        long count = collection.parallelStream()
                .filter(item -> Objects.equals(item, target))
                .count();
        System.out.println("Элемент \"" + target + "\" встречается " + count + " раз(а)");
    }
}
