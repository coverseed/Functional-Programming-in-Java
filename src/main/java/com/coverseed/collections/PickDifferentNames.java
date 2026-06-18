package com.coverseed.collections;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

public class PickDifferentNames {

    private static final List<String> friends = Arrays.asList("Brian", "Nate", "Neal", "Raju", "Sara", "Scott");

    public static void main(String[] args) {
        usePredicateFactoryFunction();
    }

    private static Predicate<String> checkIfStartsWith(final String letter) {
        return name -> name.startsWith(letter);
    }

    /**
     * 使用词法作用域移除重复
     */
    private static void useExtractedPredicateMethod() {
        final long countFriendsStartN =
                friends.stream()
                        .filter(checkIfStartsWith("N"))
                        .count();
        final long countFriendsStartB =
                friends.stream()
                        .filter(checkIfStartsWith("B"))
                        .count();

        System.out.println(countFriendsStartN);
        System.out.println(countFriendsStartB);
    }

    private static void usePredicateFactoryFunction() {
//        final Function<String, Predicate<String>> startsWithLetter =
//                (String letter) -> {
//                    Predicate<String> checkStarts = (String name) -> name.startsWith(letter);
//                    return checkStarts;
//                };

//        final Function<String, Predicate<String>> startsWithLetter =
//                (String letter) -> (String name) -> name.startsWith(letter);

        final Function<String, Predicate<String>> startsWithLetter =
                letter -> name -> name.startsWith(letter);

        final long countFriendsStartN =
                friends.stream()
                        .filter(startsWithLetter.apply("N"))
                        .count();

        final long countFriendsStartB =
                friends.stream()
                        .filter(startsWithLetter.apply("B"))
                        .count();

        System.out.println(countFriendsStartN);
        System.out.println(countFriendsStartB);
    }

}
