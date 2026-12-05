package com.study.redis.point;

import com.study.redis.point.request.MemberRegisterRequest;
import com.study.redis.point.request.PointEarnRequest;
import com.study.redis.point.request.PointUseRequest;
import com.study.redis.point.response.PointResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * 회원 포인트
 */
@RestController
@RequestMapping("/members/{userId}")
@RequiredArgsConstructor
public class PointController {

    private final PointService pointService;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void register(@PathVariable long userId, @RequestBody MemberRegisterRequest request) {
        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        pointService.register(userId, request.name());
    }

    @PostMapping("/points/earn")
    public PointResponse earnPoints(@PathVariable long userId, @RequestBody PointEarnRequest request) {
        if (request.amount() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
        }

        return new PointResponse(pointService.earn(userId, request.amount()));
    }

    @PostMapping("/points/use")
    public PointResponse use(@PathVariable long userId, @RequestBody PointUseRequest request) {
        if (request.amount() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than 0");
        }

        return new PointResponse(pointService.use(userId, request.amount()));
    }

    @ExceptionHandler(PointNotEnoughException.class)
    public ProblemDetail handlePointNotEnough(PointNotEnoughException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(MemberNotFoundException.class)
    public ProblemDetail handleMemberNotFound(MemberNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(MemberDuplicateException.class)
    public ProblemDetail handleMemberDuplicate(MemberDuplicateException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, e.getMessage());
    }
}
