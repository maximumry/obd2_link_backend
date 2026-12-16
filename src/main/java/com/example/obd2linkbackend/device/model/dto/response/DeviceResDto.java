package com.example.obd2linkbackend.device.model.dto.response;

import lombok.Data;

@Data
public class DeviceResDto {
    
    /**
     * デバイス一意のID
     */
    private String deviceId;

    /**
     * usersテーブル主キーの外部キー
     */
    private Integer userId;

    /**
     * ユーザーごとの一意の値
     */
    private String tokenHash;
}
