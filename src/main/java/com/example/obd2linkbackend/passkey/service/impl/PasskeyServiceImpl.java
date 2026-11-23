package com.example.obd2linkbackend.passkey.service.impl;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.mapper.PassKeysMapper;
import com.example.obd2linkbackend.passkey.model.enums.ReauthPurpose;
import com.example.obd2linkbackend.passkey.service.PasskeyService;
import com.example.obd2linkbackend.user.mapper.ReauthTokenMapper;
import com.example.obd2linkbackend.user.mapper.UserMapper;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PasskeyServiceImpl implements PasskeyService {

    private final PassKeysMapper passKeysMapper;
    private final UserMapper userMapper;
    private final ReauthTokenMapper reauthTokenMapper;

    @Transactional 
    @Override 
    public void deletePasskey(CustomUserDetails user, String credentialId, String reauthToken){
        byte[] credentialIdByte = Base64.getUrlDecoder().decode(credentialId);
        
        // パスキー削除処理を１件ずつ行うために、対象ユーザーを１件にロック
        userMapper.lockUserById(user.getUserId());
        boolean isPassKeyExists = passKeysMapper.existsPassKey(user.getUserId(), credentialIdByte);
        
        // パスキー登録件数を確認
        if(isPassKeyExists){
            // 1件のみのパスキーがあれば（つまり最後のパスキー登録）削除拒否をエラーを返す
            long passkeyCount = passKeysMapper.countPassKeysByUserId(user.getUserId());
            if(passkeyCount == 1){
                throw new ResponseStatusException(HttpStatus.CONFLICT);
            }
        }else{
            // 一致するパスキーがなければnotfoundを返す
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        // パスキーのトークンを確認して存在していれば削除
        reauthTokenMapper.consumeReauthToken(credentialId, user.getUserId(), user.getSessionId(), ReauthPurpose.PASSKEY_DELETE, reauthToken);
    }
    
}
