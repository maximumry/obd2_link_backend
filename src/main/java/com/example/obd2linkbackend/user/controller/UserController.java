package com.example.obd2linkbackend.user.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.user.model.dto.UpdateDisplayNameReqDto;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;
import com.example.obd2linkbackend.user.service.UserService;

import jakarta.validation.Valid;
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

    @PatchMapping
    public ResponseEntity<Void> updateDisplayName(@AuthenticationPrincipal CustomUserDetails user, @Valid @RequestBody UpdateDisplayNameReqDto request) {
        userService.updateDisplayName(user, request);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(@AuthenticationPrincipal CustomUserDetails user, @RequestHeader("X-Reauth-Token") String reauthToken){
        userService.deleteAccount(user, reauthToken);
        return ResponseEntity.noContent().build();
    }
    
}
