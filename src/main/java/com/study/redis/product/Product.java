package com.study.redis.product;

import java.io.Serializable;

/**
 * 상품. price는 원 단위 정수다. 금액에는 부동소수점을 쓰지 않는다.
 */
public record Product(long id, String name, long price) implements Serializable {
}
