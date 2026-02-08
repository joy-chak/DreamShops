package com.projects.DreamShops.services.cart;


import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Cart;
import com.projects.DreamShops.models.CartItem;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.repositories.CartItemRepository;
import com.projects.DreamShops.repositories.CartRepository;
import com.projects.DreamShops.services.product.ProductServiceInterface;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class CartItemService implements CartItemServiceInterface{

    private final CartItemRepository cartItemRepository;
    private final ProductServiceInterface productService;
    private final CartServiceInterface cartService;
    private final CartRepository cartRepository;

    @Override
    public void addCartItem(Long cartId, Long productId, int quantity) {
        //1. Get the cart
        //2. Get the product
        //3. Check if the product is present in the cart
        //4. If yes, then increase the quantity with the requested quantity
        //5. If no, then initiate a new cartItem entry


        Cart cart = cartService.getCart(cartId);
        Product product = productService.getProductById(productId);

        CartItem cartItem = cart.getCartItemSet()
                .stream()
                .filter(item -> item.getProduct()
                        .getId()
                        .equals(productId))
                .findFirst()
                .orElse(new CartItem());

        if(cartItem.getId() == null){
            cartItem.setCart(cart);
            cartItem.setProduct(product);
            cartItem.setQuantity(quantity);
            cartItem.setUnitPrice(product.getPrice());
        }
        else{
            cartItem.setQuantity(cartItem.getQuantity() + quantity);
        }

        cartItem.setTotalPrice();
        cart.addItem(cartItem);
        cartRepository.save(cart);

    }

    @Override
    public void removeCartItem(Long cartId, Long productId) {
        Cart cart = cartService.getCart(cartId);

        CartItem itemToRemove = getCartItem(cartId, productId);

        cart.removeItem(itemToRemove);
        cartRepository.save(cart);
    }

    @Override
    public void updateItemQuantity(Long cartId, Long productId, int quantity) {
        Cart cart = cartService.getCart(cartId);
        cart.getCartItemSet()
                .stream()
                .filter(item -> item.getProduct()
                        .getId()
                        .equals(productId))
                .findFirst()
                .ifPresent(item -> {
                    item.setQuantity(quantity);
                    item.setUnitPrice(item.getProduct().getPrice());
                    item.setTotalPrice();
                        });

        cart.updateTotalAmount();
        var totalAmount = cart.getTotalAmount();
        cart.setTotalAmount(totalAmount);
        cartRepository.save(cart);
    }


    @Override
    public CartItem getCartItem(Long cartId, Long productId){
        Cart cart =cartService.getCart(cartId);

        return cart.getCartItemSet()
                .stream()
                .filter(item -> item.getProduct()
                        .getId()
                        .equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Product not found!"));

    }
}
