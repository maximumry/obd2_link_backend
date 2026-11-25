package com.example.obd2linkbackend.passkey.service.impl;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;

import javax.naming.directory.NoSuchAttributeException;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.mapper.PassKeysMapper;
import com.example.obd2linkbackend.passkey.model.dto.response.PasskeyListItemResDto;
import com.example.obd2linkbackend.passkey.model.entity.PassKeyEntity;
import com.example.obd2linkbackend.passkey.model.enums.ReauthPurpose;
import com.example.obd2linkbackend.passkey.service.PasskeyService;
import com.example.obd2linkbackend.user.mapper.ReauthTokenMapper;
import com.example.obd2linkbackend.user.mapper.UserMapper;
import com.example.obd2linkbackend.user.service.SessionService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class PasskeyServiceImpl implements PasskeyService {

    private final PassKeysMapper passKeysMapper;
    private final UserMapper userMapper;
    private final ReauthTokenMapper reauthTokenMapper;
    private final SessionService sessionService;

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
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(reauthToken.getBytes(StandardCharsets.UTF_8));
            String hexFormat = HexFormat.of().formatHex(bytes);
            int tokenCount = reauthTokenMapper.consumeReauthToken(hexFormat, user.getUserId(), user.getSessionId(), ReauthPurpose.PASSKEY_DELETE, credentialId);
            if(tokenCount != 1){
                // トークンが存在しなかった場合 409コードをレスポンス
                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
            }
            int deletePasskeyCount = passKeysMapper.deletePassKey(user.getUserId(), credentialIdByte);
            if(deletePasskeyCount != 1){
                //パスキー削除にDB側で失敗した場合に404をレスポンス
                throw new ResponseStatusException(HttpStatus.NOT_FOUND);
            }

            // パスキーを削除したので、ユーザーIDからユーザーの全セッションを無効にする処理へ移行
            sessionService.invalidateAllSessions(user.getUserId());
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException("ハッシュアルゴリズムが見つかりません");
        }
    }

    /**
     * ユーザーが保持しているパスキー一覧の取得
     */
    public List<PasskeyListItemResDto> selectPassKeyByUserId(CustomUserDetails user){
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();

        return passKeysMapper.selectPassKeyByUserId(user.getUserId()).stream()
            .map(passkey -> new PasskeyListItemResDto(
                encoder.encodeToString(passkey.getCredentialId()),
                passkey.getName(),
                passkey.getCreatedAt()
            ))
            .toList();
    }
    
}
