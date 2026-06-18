package com.coverseed.collections;

import java.util.Arrays;
import java.util.List;

/**
 * 跳过值
 */
public class SkipElements {

    private static final List<String> friends = Arrays.asList("Brian", "Nate", "Neal", "Raju", "Sara", "Scott");

    public static void main(String[] args) {
        friends.stream()
                // 当条件满足时，就丢弃这些元素；一旦遇到第一个不满足条件的元素，就停止丢弃，并保留后面所有的元素（不管后面的元素还满不满足条件）
                .dropWhile(name -> name.length() > 4)
                .map(String::toUpperCase)
                .forEach(System.out::println);
    }

}
