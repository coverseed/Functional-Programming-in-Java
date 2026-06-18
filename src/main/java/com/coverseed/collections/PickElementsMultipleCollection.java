package com.coverseed.collections;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * 复用 lambda 表达式
 */
public class PickElementsMultipleCollection {

    private static final List<String> friends = Arrays.asList("Brian", "Nate", "Neal", "Raju", "Sara", "Scott");

    private static final List<String> editors = Arrays.asList("Brian", "Jackie", "John", "Mike");

    private static final List<String> comrades = Arrays.asList("Kate", "Ken", "Nick", "Paula", "Zach");

    public static void main(String[] args) {
        final Predicate<String> startsWithN = name -> name.startsWith("N");

        final long countFriendsStartN =
                friends.stream()
                        .filter(startsWithN)
                        .count();
        final long countEditorsStartN =
                editors.stream()
                        .filter(startsWithN)
                        .count();
        final long countComradesStartN =
                comrades.stream()
                        .filter(startsWithN)
                        .count();

        System.out.println(countFriendsStartN);
        System.out.println(countComradesStartN);
        System.out.println(countEditorsStartN);
    }

}
