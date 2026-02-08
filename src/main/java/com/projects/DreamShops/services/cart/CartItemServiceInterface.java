package com.projects.DreamShops.services.cart;


import com.projects.DreamShops.models.CartItem;

public interface CartItemServiceInterface {

    void addCartItem(Long cartId, Long productId, int quantity);

    void removeCartItem(Long cartId, Long productId);

    void updateItemQuantity(Long cartId, Long productId, int quantity);

    CartItem getCartItem(Long cartId, Long productId);
}
