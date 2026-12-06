package com.example.obd2linkbackend.user.service;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;

@Service 
public interface UserService {

    void deleteUser(Integer usreId);

    UserResDto getUserInfo(CustomUserDetails user);

    void updateDisplayName(Integer userId, String displayName);
    
}
