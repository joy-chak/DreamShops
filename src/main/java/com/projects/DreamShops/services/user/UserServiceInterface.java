package com.projects.DreamShops.services.user;

import com.projects.DreamShops.dtos.UserDto;
import com.projects.DreamShops.models.User;
import com.projects.DreamShops.request.CreateUserRequest;
import com.projects.DreamShops.request.UpdateUserRequest;

public interface UserServiceInterface {

    User getUserById(Long userId);

    User createUser(CreateUserRequest request);

    User updateUser(UpdateUserRequest request, Long userId);

    void deleteUser(Long userId);

    UserDto convertToDto(User user);

    User getAuthenticatedUser();
}
