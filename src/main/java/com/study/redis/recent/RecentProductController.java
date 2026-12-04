package com.study.redis.recent;

import com.study.redis.recent.response.RecentProductsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/{userId}/recent-products")
@RequiredArgsConstructor
public class RecentProductController {

    private final RecentProductService recentProductService;

    @PostMapping("/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void record(@PathVariable long userId, @PathVariable long productId) {
        recentProductService.record(userId, productId);
    }

    @GetMapping
    public RecentProductsResponse findRecent(@PathVariable long userId) {
        return new RecentProductsResponse(recentProductService.findRecent(userId));
    }
}
