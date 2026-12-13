package com.example.obd2linkbackend.user.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Objects;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.mapper.AuthChallengeMapper;
import com.example.obd2linkbackend.passkey.model.enums.ReauthPurpose;
import com.example.obd2linkbackend.user.mapper.ReauthTokenMapper;
import com.example.obd2linkbackend.user.mapper.UserMapper;
import com.example.obd2linkbackend.user.model.dto.UpdateDisplayNameReqDto;
import com.example.obd2linkbackend.user.model.dto.response.UserResDto;
import com.example.obd2linkbackend.user.model.entity.UserEntity;
import com.example.obd2linkbackend.user.service.UserService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class UserServiceImpl  implements UserService{

    private final UserMapper userMapper;
    private final ReauthTokenMapper reauthTokenMapper;
    private final AuthChallengeMapper authChallengeMapper;

    @Override
    @Transactional
    public void deleteAccount(CustomUserDetails user, String reauthToken) {
        // TODO: 認証済みユーザーのIDで削除対象のユーザーをロックする
        Integer userId = userMapper.lockUserById(user.getUserId());
        if(Objects.isNull(userId)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        
        // 現在のユーザーとセッションに紐づく ACCOUNT_DELETE の再認証トークンを検証・消費する
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(reauthToken.getBytes(StandardCharsets.UTF_8));
            String hexFormat = HexFormat.of().formatHex(bytes);
            int tokenCount = reauthTokenMapper.consumeReauthToken(
                hexFormat,
                user.getUserId(),
                user.getSessionId(),
                ReauthPurpose.ACCOUNT_DELETE,
                null
            );
            if(tokenCount != 1){
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException("ハッシュアルゴリズムが見つかりません");
        }

        // 全セッションを無効化し、パスキーや走行データなどの関連データを削除する
        // 走行データ削除は走行データ保存処理実装後に行う!!!
        UserEntity userEntity = userMapper.getUser(userId);
        authChallengeMapper.deleteByUserHandle(userEntity.getUserHandle());

        // ユーザーを削除し、削除件数が1件であることを確認する
        int deleteCount = userMapper.deleteUser(userId);
        if(deleteCount != 1){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override 
    @Transactional 
    public UserResDto getUserInfo(CustomUserDetails user){
        UserEntity userEntity = userMapper.getUser(user.getUserId());
        // レスポンス用DTOへ詰め替え
        UserResDto dto = new UserResDto();
        dto.setEmail(userEntity.getEmail());
        dto.setDisplayName(userEntity.getDisplayName());
        return dto;
    }

    @Override
    public void updateDisplayName(CustomUserDetails user, UpdateDisplayNameReqDto request) {
        if (userMapper.updateDisplayName(user.getUserId(), request.getDisplayName()) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }
    
}
