package com.study.redis.point;

public class MemberDuplicateException extends RuntimeException {
    public MemberDuplicateException(long userId) {
        super("Member duplicate for userId: " + userId);
    }
}
