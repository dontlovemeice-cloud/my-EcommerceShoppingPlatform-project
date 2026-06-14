package com.ecommerce.common;

public final class RedisConstants {

    public static final String PRODUCT_DETAIL_PREFIX = "product:detail:";
    public static final String PRODUCT_LIST_PREFIX = "product:list:";
    public static final String CART_PREFIX = "cart:";
    public static final String TOKEN_PREFIX = "token:";
    public static final String BLACKLIST_PREFIX = "blacklist:";

    public static final long PRODUCT_CACHE_TTL = 3600;
    public static final long PRODUCT_LIST_CACHE_TTL = 600;
    public static final long CART_CACHE_TTL = 86400;

    private RedisConstants() {
    }
}
