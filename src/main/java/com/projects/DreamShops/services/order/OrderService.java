package com.projects.DreamShops.services.order;

import com.projects.DreamShops.dtos.OrderDto;
import com.projects.DreamShops.dtos.OrderItemDto;
import com.projects.DreamShops.enums.OrderStatus;
import com.projects.DreamShops.exceptions.ResourceNotFoundException;
import com.projects.DreamShops.models.Cart;
import com.projects.DreamShops.models.Order;
import com.projects.DreamShops.models.OrderItem;
import com.projects.DreamShops.models.Product;
import com.projects.DreamShops.repositories.OrderRepository;
import com.projects.DreamShops.repositories.ProductRepository;
import com.projects.DreamShops.services.cart.CartServiceInterface;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService implements  OrderServiceInterface{

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CartServiceInterface cartService;
    private final ModelMapper modelMapper;


    @Override
    public Order placeOrder(Long userId) {
        Cart cart = cartService.getCartByUserId(userId);
        Order order = createOrder(cart);
        List<OrderItem> orderItemList = createOrderItems(order, cart);
        order.setOrderItemSet(new HashSet<>(orderItemList));
        order.setTotalAmount(calculateTotalPrice(orderItemList));

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(cart.getId());

        return savedOrder;
    }


    //helper method for "placeOrder" method
    private Order createOrder(Cart cart){
        Order order = new Order();
        order.setUser(cart.getUser());
        order.setOrderStatus(OrderStatus.PENDING);
        order.setOrderDate(LocalDate.now());
        return order;
    }

    //helper method for "placeOrder" method
    private List<OrderItem> createOrderItems(Order order, Cart cart){
        return cart.getCartItemSet()
                .stream()
                .map(item -> {
                    Product product = item.getProduct();
                    product.setInventory( product.getInventory() - item.getQuantity());
                    productRepository.save(product);

                    return new OrderItem(
                            order,
                            product,
                            item.getQuantity(),
                            item.getUnitPrice());
                })
                .toList();
    }


    //helper method for "placeOrder" method
    private BigDecimal calculateTotalPrice(List<OrderItem> orderItemList){

        return orderItemList.stream()
                .map(item -> item.getPrice()
                        .multiply(new BigDecimal(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

    }

    @Override
    public Order getOrder(Long orderId){

        return   orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found!"));
    }

    @Override
    public List<Order> getUserOrders(Long userId){
        return orderRepository.findByUserId(userId);
    }


    @Override
    public OrderDto convertToDto(Order order){
        return modelMapper.map(order, OrderDto.class);
    }

    @Override
    public List<OrderDto> getConvertedList(List<Order> orderList) {
        return orderList.stream()
                .map(this :: convertToDto)
                .toList();
    }

    @Override
    public OrderItemDto convertToOrderItemDto(OrderItem orderItem){
        return modelMapper.map(orderItem, OrderItemDto.class);
    }

    @Override
    public List<OrderItemDto> getConvertedOrderItemDtoList(List<OrderItem> orderItemList){
        return orderItemList.stream()
                .map(this :: convertToOrderItemDto)
                .toList();
    }
}
