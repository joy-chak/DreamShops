package com.projects.DreamShops.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class OrderDto {

    private Long id;
    private LocalDate orderDate;
    private BigDecimal totalAmount;

    private List<OrderItemDto> orderItemDtoList;


    private Long userId;
    private String orderStatus;
}
