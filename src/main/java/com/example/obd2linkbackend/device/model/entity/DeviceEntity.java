package com.example.obd2linkbackend.device.model.entity;

import lombok.Data;

@Data
public class DeviceEntity {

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
