package com.projects.DreamShops.services.order;

import com.projects.DreamShops.dtos.OrderDto;
import com.projects.DreamShops.dtos.OrderItemDto;
import com.projects.DreamShops.models.Order;
import com.projects.DreamShops.models.OrderItem;

import java.util.List;

public interface OrderServiceInterface {


    Order placeOrder(Long userId);

    Order getOrder(Long orderId);

    List<Order> getUserOrders(Long userId);

    OrderDto convertToDto(Order order);

    List<OrderDto> getConvertedList(List<Order> orderList);

    OrderItemDto convertToOrderItemDto(OrderItem orderItem);

    List<OrderItemDto> getConvertedOrderItemDtoList(List<OrderItem> orderItemList);
}
