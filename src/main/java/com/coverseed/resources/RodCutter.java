package com.coverseed.resources;

import java.util.List;

public class RodCutter {
    private boolean mustFail;

    public RodCutter(final boolean fail) {
        mustFail = fail;
    }

    public void setPrices(final List<Integer> prices) {
        //...
        if (mustFail) {
            throw new RodCutterException("价格无效");
        }
    }

    public int maxProfit(final int length) {
        if (length == 0) {
            throw new RodCutterException("长度应该大于零");
        }
        return 0;
    }
}
