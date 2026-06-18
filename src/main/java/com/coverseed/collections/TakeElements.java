package com.coverseed.collections;

import java.util.Arrays;
import java.util.List;

/**
 * 终止迭代
 */
public class TakeElements {

    private static final List<String> friends = Arrays.asList("Brian", "Nate", "Neal", "Raju", "Sara", "Scott");

    public static void main(String[] args) {
        friends.stream()
                // 只要条件满足，就一直拿数据；一旦遇到第一个不满足条件的元素，就立刻“关闸门”，后面所有的元素直接倒掉，哪怕后面还有满足条件的也不要了。
                .takeWhile(name -> name.length() > 4)
                .map(String::toUpperCase)
                .forEach(System.out::println);
    }

}
