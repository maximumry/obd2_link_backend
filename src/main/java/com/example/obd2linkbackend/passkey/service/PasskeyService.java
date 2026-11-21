package com.example.obd2linkbackend.passkey.service;

import org.springframework.stereotype.Service;

import com.example.obd2linkbackend.auth.CustomUserDetails;

@Service 
public interface PasskeyService {

    void deletePasskey(CustomUserDetails user, String credentialId, String reauthToken);
    
}
