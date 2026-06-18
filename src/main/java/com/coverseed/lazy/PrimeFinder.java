package com.coverseed.lazy;

import java.util.stream.IntStream;

/**
 * 判断某个数是否为质数
 */
public class PrimeFinder {
    public static boolean isPrime(final int number) {
        return number > 1 &&
                IntStream.rangeClosed(2, (int) Math.sqrt(number))
                        .noneMatch(divisor -> number % divisor == 0);
    }
}
