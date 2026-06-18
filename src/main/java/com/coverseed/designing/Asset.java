package com.coverseed.designing;

/**
 * 资产
 */
public class Asset {
    public enum AssetType {
        /**
         * 债券
         */
        BOND,
        /**
         * 股票
         */
        STOCK
    }

    ;

    private final AssetType type;
    private final int value;

    public Asset(final AssetType assetType, final int assetValue) {
        type = assetType;
        value = assetValue;
    }

    public AssetType getType() {
        return type;
    }

    public int getValue() {
        return value;
    }

}
