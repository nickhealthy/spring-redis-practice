package com.study.redis.cart;

import com.study.redis.cart.request.AddCartItemRequest;
import com.study.redis.cart.response.CartItemResponse;
import com.study.redis.cart.response.CartResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/users/{userId}/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/items")
    public CartItemResponse addItem(@PathVariable long userId, @RequestBody AddCartItemRequest request) {
        if (request.quantity() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "수량은 1이상이어야 합니다.");
        }
        long total = cartService.addItem(userId, request.productId(), request.quantity());
        return new CartItemResponse(request.productId(), total);
    }

    @GetMapping
    public CartResponse getCart(@PathVariable long userId) {
        return CartResponse.from(cartService.getItems(userId));
    }

    @DeleteMapping("/items/{productId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable long userId, @PathVariable long productId) {
        cartService.removeItem(userId, productId);
    }
}
