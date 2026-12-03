package com.study.redis.product;

import com.study.redis.product.response.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

//    private final ProductServiceV1 productService;
//    private final ProductServiceV2 productService;
    private final ProductServiceV3 productService;

    @GetMapping("/{id}")
    public ProductResponse getProduct(@PathVariable long id) {
        return ProductResponse.from(productService.getProduct(id));
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public ProblemDetail handleNotFoundException(ProductNotFoundException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
    }
}
