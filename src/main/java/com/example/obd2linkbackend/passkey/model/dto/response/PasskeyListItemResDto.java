package com.example.obd2linkbackend.passkey.model.dto.response;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data 
@AllArgsConstructor 
public class PasskeyListItemResDto {

    private String credentialId;

    private String name;

    private Instant createdAt;
    
}
