package com.example.obd2linkbackend.user.service.impl;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.user.mapper.UserMapper;
import com.example.obd2linkbackend.user.model.dto.UpdateDisplayNameReqDto;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;
import com.example.obd2linkbackend.user.model.entity.UserEntity;
import com.example.obd2linkbackend.user.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserServiceImpl  implements UserService{

    private final UserMapper userMapper;

    @Override 
    @Transactional 
    public void deleteUser(Integer userId){
        
    }

    @Override 
    @Transactional 
    public UserResDto getUserInfo(CustomUserDetails user){
        UserEntity userEntity = userMapper.getUser(user.getUserId());
        // レスポンス用DTOへ詰め替え
        UserResDto dto = new UserResDto();
        dto.setEmail(userEntity.getEmail());
        dto.setDisplayName(userEntity.getDisplayName());
        return dto;
    }

    @Override
    public void updateDisplayName(CustomUserDetails user, UpdateDisplayNameReqDto request) {
        if (userMapper.updateDisplayName(user.getUserId(), request.getDisplayName()) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
    
}
