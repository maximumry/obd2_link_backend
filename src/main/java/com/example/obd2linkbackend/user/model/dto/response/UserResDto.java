package com.example.obd2linkbackend.user.model.dto.response;

import lombok.Data;

@Data 
public class UserResDto {
    
    /**
     * メールアドレス
     */
    private String email;

    /**
     * 表示名
     */
    private String displayName;
}
