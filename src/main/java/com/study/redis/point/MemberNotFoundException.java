package com.study.redis.point;

public class MemberNotFoundException extends RuntimeException {
    public MemberNotFoundException(long userId) {
        super("Member not found for userId: " + userId);
    }
}
