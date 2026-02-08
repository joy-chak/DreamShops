package com.projects.DreamShops.controllers;

import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Cart;
import com.projects.DreamShops.responses.ApiResponse;
import com.projects.DreamShops.services.cart.CartServiceInterface;
import jakarta.persistence.NamedQuery;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Not;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@RequiredArgsConstructor
@RestController
@RequestMapping("${api.prefix}/carts")
public class CartController {

    private final CartServiceInterface cartService;


    @GetMapping("/{cartId}/my-cart")
    public ResponseEntity<ApiResponse> getCart(
            @PathVariable Long cartId) {
        try {
            Cart cart = cartService.getCart(cartId);

            return ResponseEntity.ok(new ApiResponse("Succes", cart));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }


    @DeleteMapping("/{cartId}/clear")
    public ResponseEntity<ApiResponse> clearCart(
            @PathVariable  Long cartId) {

        try {
            cartService.clearCart(cartId);
            return  ResponseEntity.ok(new ApiResponse("Success", null));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }

    }

    @GetMapping("/{cartId}/cart/total-price")
    public ResponseEntity<ApiResponse> getTotalAmount(
            @PathVariable Long cartId) {
        try {
            var totalPrice = cartService.getTotalPrice(cartId);
            return ResponseEntity.ok(new ApiResponse("Success", totalPrice));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(NOT_FOUND)
                    .body(new ApiResponse(e.getMessage(), null));
        }
    }
}
