package com.example.obd2linkbackend.user.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;
import com.example.obd2linkbackend.user.service.UserService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/me")
@RequiredArgsConstructor 
public class UserController {

    private final UserService userService;

    @GetMapping
    public UserResDto getUserInfo(@AuthenticationPrincipal CustomUserDetails user){
        return userService.getUserInfo(user);
    }
    
}
