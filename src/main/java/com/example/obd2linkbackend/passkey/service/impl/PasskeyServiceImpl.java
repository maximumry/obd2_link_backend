package com.example.obd2linkbackend.passkey.service.impl;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.mapper.PassKeysMapper;
import com.example.obd2linkbackend.passkey.service.PasskeyService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PasskeyServiceImpl implements PasskeyService {

    private final PassKeysMapper passKeysMapper;

    @Transactional 
    @Override 
    public void deletePasskey(CustomUserDetails user, String credentialId, String reauthToken){
        byte[] credentialIdByte = credentialId.getBytes(StandardCharsets.UTF_8);
        passKeysMapper.existsPassKey(user.getUserId(), credentialIdByte);
    }
    
}
