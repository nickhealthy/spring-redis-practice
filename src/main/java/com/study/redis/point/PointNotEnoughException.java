package com.study.redis.point;

public class PointNotEnoughException extends RuntimeException {
    public PointNotEnoughException() {
        super("현재 보유하신 포인트가 사용하실 포인트보다 부족합니다.");
    }
}
