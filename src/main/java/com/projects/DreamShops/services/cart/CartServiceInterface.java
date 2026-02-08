package com.projects.DreamShops.services.cart;

import com.projects.DreamShops.models.Cart;
import com.projects.DreamShops.models.User;

import java.math.BigDecimal;

public interface CartServiceInterface {

    Cart getCart(Long cartId);

    void clearCart(Long id);

    BigDecimal getTotalPrice(Long id);

    Cart initializeNewCart(User user);

    Cart getCartByUserId(Long userId);
}
