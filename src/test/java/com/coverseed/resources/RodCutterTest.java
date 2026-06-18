package com.coverseed.resources;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 创建简洁的异常测试
 */
public class RodCutterTest {

    private RodCutter rodCutter;
    private List<Integer> prices;

    protected RodCutter createCutter() {
        return new RodCutter(false);
    }

    @BeforeEach
    public void initialize() {
        rodCutter = createCutter();
        prices = Arrays.asList(1, 1, 2, 2, 3, 4, 5);
    }

    /**
     * 使用 try 和 catch 的冗长测试
     */
    @Test
    public void verboseExceptionTest() {
        rodCutter.setPrices(prices);

        try {
            rodCutter.maxProfit(0);
            fail("Expected exception for zero length");
        } catch (RodCutterException ex) {
            assertTrue(true);
        }
    }

    /**
     * 使用注解的过短测试
     */
//    @Test(expected = RodCutterException.class) // JUnit 4 特性
//    public void TerseExceptionTest() {
//        rodCutter.setPrices(prices);
//        rodCutter.maxProfit(0);
//    }

    /**
     * 使用 lambda 表达式的简洁测试
     */
    @Test
    public void ConciseExceptionTest() {
        rodCutter.setPrices(prices);

        Exception ex = assertThrows(RodCutterException.class, () -> rodCutter.maxProfit(0));

        assertEquals("长度应该大于零", ex.getMessage());
    }

}
