package com.projects.DreamShops.dtos;

import com.projects.DreamShops.models.Cart;
import lombok.Data;

import java.util.List;

@Data
public class UserDto {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;

    private List<OrderDto> orderList;

    private Cart cart;
}
