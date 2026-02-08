package com.projects.DreamShops.services.cart;

import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Cart;
import com.projects.DreamShops.models.User;
import com.projects.DreamShops.repositories.CartItemRepository;
import com.projects.DreamShops.repositories.CartRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;


@RequiredArgsConstructor
@Service
public class CartService implements CartServiceInterface{

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final AtomicLong cartIdGenerator = new AtomicLong(0);


    @Override
    public Cart getCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResourceNotFoundException("Not found!"));

        BigDecimal totalAmounAmount = cart.getTotalAmount();
        cart.setTotalAmount(totalAmounAmount);

        return cartRepository.save(cart);
    }


    @Transactional
    @Override
    public void clearCart(Long cartId) {

        Cart cart = getCart(cartId);

        cartItemRepository.deleteAllByCartId(cartId);
        cart.getCartItemSet().clear();

        cartRepository.deleteById(cartId);

    }


    @Override
    public BigDecimal getTotalPrice(Long cartId) {
        Cart cart = getCart(cartId);
        return cart.getTotalAmount();
    }


    @Override
    public Cart initializeNewCart(User user) {

        return Optional.ofNullable(getCartByUserId(user.getId()))
                .orElseGet(() -> {
                    Cart cart = new Cart();
                    cart.setUser(user);
                    return cartRepository.save(cart);
                });
    }


    @Override
    public Cart getCartByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }
}
