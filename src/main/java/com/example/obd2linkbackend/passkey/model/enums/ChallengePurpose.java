package com.example.obd2linkbackend.passkey.model.enums;

public enum ChallengePurpose {
    REGISTRATION,   // 初回登録
    PASSKEY_ADD,    // ログイン中のパスキー追加
    LOGIN,          // ログイン
    AUTHENTICATION  // ログイン後の再認証
}
