package com.example.obd2linkbackend.device.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.codec.Hex;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.device.mapper.DeviceMapper;
import com.example.obd2linkbackend.device.model.dto.response.DeviceResDto;
import com.example.obd2linkbackend.device.model.entity.DeviceEntity;
import com.example.obd2linkbackend.device.service.DeviceService;
import com.example.obd2linkbackend.passkey.model.enums.ReauthPurpose;
import com.example.obd2linkbackend.user.mapper.ReauthTokenMapper;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DeviceServiceImpl implements DeviceService {

    private final DeviceMapper deviceMapper;
    private final SecureRandom secureRandom = new SecureRandom();
    private final ReauthTokenMapper reauthTokenMapper;

    @Override
    public DeviceResDto insertDevice(CustomUserDetails user){
        // entityにDBに保存する値を設定
        DeviceEntity entity = new DeviceEntity();
        entity.setUserId(user.getUserId());

        String deviceId = UUID.randomUUID().toString();
        entity.setDeviceId(deviceId);

        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            entity.setTokenHash(HexFormat.of().formatHex(hash));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256が利用できません", ex);
        }

        deviceMapper.insertDevice(entity);

        //レスポンス用DTOに詰め替えて戻り値にする
        DeviceResDto dto = new DeviceResDto();
        dto.setDeviceId(deviceId);
        dto.setUserId(user.getUserId());
        dto.setToken(token);
        return dto;
    }

    @Override
    public DeviceResDto getDevice(CustomUserDetails user) {
        DeviceEntity entity = deviceMapper.getDevice(user.getUserId());
        if (entity == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        DeviceResDto dto = new DeviceResDto();
        dto.setDeviceId(entity.getDeviceId());
        dto.setUserId(entity.getUserId());
        return dto;
    }

    @Override
    public DeviceResDto generateDeviceToken(CustomUserDetails user, String reauthToken){
        // ユーザーが持っているデータロガー機器を検索
        DeviceEntity entity = deviceMapper.getDevice(user.getUserId());
        if(entity == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        int tokenCount = reauthTokenMapper.consumeReauthToken(
            reauthToken,
            user.getUserId(),
            user.getSessionId(),
            ReauthPurpose.DEVICE_TOKEN_REISSUE,
            entity.getDeviceId()
        );

        if(tokenCount != 1){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        
        // トークンを再生成して再度同じDBレコードへ保存
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(token.getBytes(StandardCharsets.UTF_8));
            String hexFormat = HexFormat.of().formatHex(hash);
            entity.setTokenHash(hexFormat);
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException("SHA-256が利用できません" + ex);
        }
        deviceMapper.updateDevice(entity.getUserId(), entity.getDeviceId(), entity.getTokenHash());

        // レスポンス用DTOに新規トークンを含めてレスポンス
        DeviceResDto dto = new DeviceResDto();
        dto.setDeviceId(entity.getDeviceId());
        dto.setUserId(entity.getUserId());
        dto.setToken(token);
        return dto;
    }
}
