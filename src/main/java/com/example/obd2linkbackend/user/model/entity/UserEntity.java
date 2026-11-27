package com.example.obd2linkbackend.user.model.entity;

import java.time.Instant;

import lombok.Data;

@Data 
public class UserEntity {

    /**
     * ユーザーID
     * 主キー
     */
    private Integer id;

    /** WebAuthnの初回登録と追加登録で共有するユーザー識別子 */
    private byte[] userHandle;

    /**
     * メールアドレス
     */
    private String email;

    /**
     * 表示名
     */
    private String displayName;

    /**
     * 作成日時
     */
    private Instant createdAt;

    public static UserEntity create(String email, String displayName){
        UserEntity entity = new UserEntity();
        entity.email = email;
        entity.displayName = displayName;
        return entity;
    }
    
}
