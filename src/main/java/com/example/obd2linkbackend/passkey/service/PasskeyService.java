package com.example.obd2linkbackend.passkey.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.model.dto.response.PasskeyListItemResDto;

@Service 
public interface PasskeyService {

    void deletePasskey(CustomUserDetails user, String credentialId, String reauthToken);

    List<PasskeyListItemResDto> selectPassKeyByUserId(CustomUserDetails user);
    
}
