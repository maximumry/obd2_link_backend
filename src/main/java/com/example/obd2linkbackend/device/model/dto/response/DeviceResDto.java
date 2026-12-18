package com.example.obd2linkbackend.device.model.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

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
     * 端末登録時に返す送信用トークン
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @lombok.ToString.Exclude
    private String token;
}
