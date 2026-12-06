package com.example.obd2linkbackend.user.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;
import com.example.obd2linkbackend.user.service.UserService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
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
    public ResponseEntity<Void> updateDisplayName(
        @AuthenticationPrincipal CustomUserDetails user,
        @Valid @RequestBody UpdateDisplayNameReqDto request
    ) {
        return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
    }

    @Data
    public static class UpdateDisplayNameReqDto {

        @NotBlank(message = "ユーザー名は必須です")
        @Size(max = 64, message = "ユーザー名は64文字以内で入力して下さい")
        private String displayName;
    }
    
}
