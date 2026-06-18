package com.coverseed.recur;

import static com.coverseed.recur.TailCalls.call;
import static com.coverseed.recur.TailCalls.done;

// todo...
public class Factorial {

    /**
     * 计算阶乘（未优化的递归）
     */
    public static int factorialRec(final int number) {
        if (number == 1) {
            return number;
        }
        return number * factorialRec(number - 1);
    }

    public static TailCall<Integer> factorialTailRec(final int factorial, final int number) {
        if (number == 1) {
            return done(factorial);
        }

        return call(() -> factorialTailRec(factorial * number, number - 1));
    }

    public static void main(String[] args) {
//        System.out.println(factorialRec(20000));

        System.out.println(factorialTailRec(1, 20000).invoke());
    }


}
