package com.chalow.rideshare.service;

import com.chalow.rideshare.dto.UserDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private static final Logger LOG = LoggerFactory.getLogger(UserService.class);

    public UserDTO.UserResponse findById(Long userId) {
        // minimal stub
        return new UserDTO.UserResponse(userId, "Test", "User", "test@example.com");
    }

}
