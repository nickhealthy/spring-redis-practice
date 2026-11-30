package com.study.redis.product;

import com.study.redis.product.response.ViewCountResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products/{productId}/views")
@RequiredArgsConstructor
public class ProductViewController {

    private final ProductViewService productViewService;


    @PostMapping
    public ViewCountResponse increase(@PathVariable long productId) {
        return new ViewCountResponse(productId, productViewService.increase(productId));
    }

    @GetMapping
    public ViewCountResponse get(@PathVariable long productId) {
        return new ViewCountResponse(productId, productViewService.get(productId));
    }
}
