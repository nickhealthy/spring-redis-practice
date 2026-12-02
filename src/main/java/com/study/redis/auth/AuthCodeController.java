package com.study.redis.auth;

import com.study.redis.auth.request.IssueRequest;
import com.study.redis.auth.request.VerifyRequest;
import com.study.redis.auth.response.IssueResponse;
import com.study.redis.auth.response.VerifyResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

// Controller는 입력 형식 검증과 요청·응답 변환을, Service는 Redis 로직 작성
@RestController
@RequestMapping("/auth-codes")
@RequiredArgsConstructor
public class AuthCodeController {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^01\\d{8,9}$");

    private final AuthCodeService authCodeService;

    @PostMapping
    public IssueResponse issue(@RequestBody IssueRequest request) {
        validatePhone(request.phone());
        return new IssueResponse(authCodeService.issue(request.phone()));
    }

    @PostMapping("/verify")
    public VerifyResponse verify(@RequestBody VerifyRequest request) {
        validatePhone(request.phone());
        return new VerifyResponse(authCodeService.verify(request.phone(), request.code()));
    }

    @ExceptionHandler(TooManyVerifyAttemptsException.class)
    public ProblemDetail handleTooManyAttempts(TooManyVerifyAttemptsException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
    }

    private void validatePhone(String phone) {
        if (phone == null || !PHONE_PATTERN.matcher(phone).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "전화번호 형식이 올바르지 않습니다.");
        }
    }
}
