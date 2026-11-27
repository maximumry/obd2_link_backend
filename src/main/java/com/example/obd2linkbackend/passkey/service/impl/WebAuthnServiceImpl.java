package com.example.obd2linkbackend.passkey.service.impl;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.exception.ChallengeVerificationException;
import com.example.obd2linkbackend.passkey.mapper.AuthChallengeMapper;
import com.example.obd2linkbackend.passkey.mapper.PassKeysMapper;
import com.example.obd2linkbackend.passkey.model.entity.AuthChallengeEntity;
import com.example.obd2linkbackend.passkey.model.entity.PassKeyEntity;
import com.example.obd2linkbackend.passkey.model.entity.ReauthChallengeEntity;
import com.example.obd2linkbackend.passkey.model.enums.ChallengePurpose;
import com.example.obd2linkbackend.passkey.model.enums.ReauthPurpose;
import com.example.obd2linkbackend.passkey.service.WebAuthnService;
import com.example.obd2linkbackend.user.mapper.SessionMapper;
import com.example.obd2linkbackend.user.mapper.ReauthTokenMapper;
import com.example.obd2linkbackend.user.mapper.UserMapper;
import com.example.obd2linkbackend.user.model.dto.request.LoginReqDto;
import com.example.obd2linkbackend.user.model.dto.request.ReauthOptionsReqDto;
import com.example.obd2linkbackend.user.model.dto.request.UserReqDto;
import com.example.obd2linkbackend.user.model.dto.response.LoginResDto;
import com.example.obd2linkbackend.user.model.dto.response.ReauthResDto;
import com.example.obd2linkbackend.user.model.entity.SessionEntity;
import com.example.obd2linkbackend.user.model.entity.ReauthTokenEntity;
import com.example.obd2linkbackend.user.model.entity.UserEntity;
import com.example.obd2linkbackend.user.service.SessionService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.webauthn4j.data.AuthenticationParameters;
import com.webauthn4j.data.PublicKeyCredentialCreationOptions;
import com.webauthn4j.data.PublicKeyCredentialParameters;
import com.webauthn4j.data.PublicKeyCredentialRequestOptions;
import com.webauthn4j.data.PublicKeyCredentialRpEntity;
import com.webauthn4j.data.PublicKeyCredentialType;
import com.webauthn4j.data.UserVerificationRequirement;
import com.webauthn4j.data.client.Origin;
import com.webauthn4j.data.client.challenge.Challenge;
import com.webauthn4j.data.client.challenge.DefaultChallenge;
import com.webauthn4j.data.extension.authenticator.AuthenticationExtensionsAuthenticatorOutputs;
import com.webauthn4j.server.ServerProperty;
import com.webauthn4j.verifier.exception.VerificationException;
import com.webauthn4j.data.PublicKeyCredentialUserEntity;
import com.webauthn4j.data.RegistrationData;
import com.webauthn4j.data.AuthenticationData;
import com.webauthn4j.data.RegistrationParameters;
import com.webauthn4j.data.attestation.authenticator.AAGUID;
import com.webauthn4j.data.attestation.authenticator.AttestedCredentialData;
import com.webauthn4j.data.attestation.authenticator.COSEKey;
import com.webauthn4j.data.attestation.statement.COSEAlgorithmIdentifier;
import com.webauthn4j.data.attestation.statement.NoneAttestationStatement;
import com.webauthn4j.WebAuthnManager;
import com.webauthn4j.converter.exception.DataConversionException;
import com.webauthn4j.converter.util.ObjectConverter;
import com.webauthn4j.credential.CredentialRecord;
import com.webauthn4j.credential.CredentialRecordImpl;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service 
@RequiredArgsConstructor 
public class WebAuthnServiceImpl implements WebAuthnService{

    private final ObjectMapper objectMapper;
    private final AuthChallengeMapper authChallengeMapper;
    private final UserMapper userMapper;
    private final PassKeysMapper passKeysMapper;
    private final SessionService sessionService;
    private final SessionMapper sessionMapper;
    private final ReauthTokenMapper reauthTokenMapper;

    private static final PublicKeyCredentialRpEntity RP = new PublicKeyCredentialRpEntity("localhost", "OBD2 Link");

    // クライアントが使用する公開鍵の種類の指定と、アルゴリズムを指定
    private static final List<PublicKeyCredentialParameters> PUB_KEY_CRED_PATAMS =
        List.of(new PublicKeyCredentialParameters(
            PublicKeyCredentialType.PUBLIC_KEY,
            COSEAlgorithmIdentifier.ES256
        ));

    /**
     * パスキー登録用のチャレンジと設定情報を生成し、DBへ一時保存する
     * ユーザー端末でパスキーを作成する際に必要な情報をまとめて返却
    **/
    @Transactional 
    public PublicKeyCredentialCreationOptions generateRegistrationChallenge(UserReqDto userReqDto){
        // リクエストごとのチャレンジを生成
        Challenge challenge = new DefaultChallenge();
        byte[] challengeBytes = challenge.getValue();

        /**
         * パスキー登録時に端末へ渡すユーザー情報を作成
         * コンストラクターの第一引数はbyteの配列指定のため、バイト配列のIDを生成
        **/
        byte[] userIdBytes = new byte[32];
        new SecureRandom().nextBytes(userIdBytes);
        PublicKeyCredentialUserEntity user = new PublicKeyCredentialUserEntity(userIdBytes, userReqDto.getEmail(), userReqDto.getDisplayName());

        // チャレンジをDBへ保存
        // 引数の「registrationData」はDBへJSONで保存したいための処理
        try{
            Instant now = Instant.now();
            AuthChallengeEntity entity = AuthChallengeEntity.create(userIdBytes, challengeBytes, ChallengePurpose.REGISTRATION, objectMapper.writeValueAsString(userReqDto), now.plus(Duration.ofMinutes(5)));
            authChallengeMapper.insertChallenge(entity);
        }catch(JsonProcessingException ex){
            throw new RuntimeException(ex);
        }

        // サーバー側、公開鍵、ユーザー、チャレンジの4つの情報をまとめたオブジェクトをコントローラーへレスポンス
        return new PublicKeyCredentialCreationOptions(RP, user, challenge, PUB_KEY_CRED_PATAMS);
    }

    @Override
    @Transactional
    public PublicKeyCredentialCreationOptions generatePasskeyAdditionChallenge(
        CustomUserDetails user, String reauthToken
    ) {
        int consumed = reauthTokenMapper.consumeReauthToken(
            hashReauthToken(reauthToken), user.getUserId(), user.getSessionId(), ReauthPurpose.PASSKEY_ADD, null
        );
        if (consumed != 1) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        //ユーザーに実施してもらうチャレンジを生成
        Challenge challenge = new DefaultChallenge();
        byte[] userHandle = userMapper.getUser(user.getUserId()).getUserHandle();
        String registrationContext;
        try {
            registrationContext = objectMapper.writeValueAsString(
                Map.of("userId", user.getUserId(), "sessionId", user.getSessionId())
            );
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("追加登録チャレンジのユーザー情報を保存できません", ex);
        }

        //作成したチャレンジをDBへ保存
        authChallengeMapper.insertChallenge(AuthChallengeEntity.create(
            userHandle, challenge.getValue(), ChallengePurpose.PASSKEY_ADD, registrationContext,
            Instant.now().plus(Duration.ofMinutes(5))
        ));
        var credentialUser = new PublicKeyCredentialUserEntity(userHandle, user.getUsername(), user.getName());
        return new PublicKeyCredentialCreationOptions(RP, credentialUser, challenge, PUB_KEY_CRED_PATAMS);
    }

    @Override
    @Transactional
    public void verifyPasskeyAddition(CustomUserDetails user, String registrationResponseJSON){
        // clientDataJSONからチャレンジを取り出す
        byte[] challengeBytes;
        try{
            JsonNode registrationNode = objectMapper.readTree(registrationResponseJSON);
            byte[] clientDataJson = Base64.getUrlDecoder().decode(
                registrationNode.path("response").path("clientDataJSON").asText()
            );
            JsonNode clientData = objectMapper.readTree(clientDataJson);
            String encodedChallenge = clientData.path("challenge").asText();
            if(encodedChallenge.isEmpty()){
                throw new IllegalArgumentException("challenge がありません");
            }
            challengeBytes = Base64.getUrlDecoder().decode(encodedChallenge);
        }catch(IOException | IllegalArgumentException ex){
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clientDataJSONの形式が正しくありません", ex);
        }

        // 追加登録用に発行した有効なチャレンジを取得
        AuthChallengeEntity challenge = authChallengeMapper.selectChallenge(challengeBytes, ChallengePurpose.PASSKEY_ADD);
        if(challenge == null){
            throw new ChallengeVerificationException("チャレンジが見つからないか、期限切れです");
        }

        // 発行時に保存したユーザーとセッションが、現在のログイン情報と一致するか確認
        JsonNode context;
        try{
            context = objectMapper.readTree(challenge.getPendingUserData());
        }catch(JsonProcessingException ex){
            throw new IllegalStateException("追加登録チャレンジの情報を読み取れません", ex);
        }
        if(context == null || !user.getUserId().toString().equals(context.path("userId").asText())
                || !user.getSessionId().toString().equals(context.path("sessionId").asText())){
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }

        RegistrationData registrationData = verifyRegistrationResponse(registrationResponseJSON, challenge);
        consumeRegistrationChallenge(challenge);
        try {
            savePasskey(registrationData, user.getUserId());
        } catch (DuplicateKeyException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "パスキーは既に登録されています", ex);
        }
    }

    /**
     * 初回登録の応答を検証し、新しいユーザーとパスキーを登録する。
     */
    @Override
    @Transactional
    public void verifyChallenge(String registrationResponseJSON) {
        AuthChallengeEntity challenge = findRegistrationChallenge(
            registrationResponseJSON, ChallengePurpose.REGISTRATION
        );
        RegistrationData registrationData = verifyRegistrationResponse(registrationResponseJSON, challenge);
        consumeRegistrationChallenge(challenge);

        UserReqDto userReqDto;
        try {
            userReqDto = objectMapper.readValue(challenge.getPendingUserData(), UserReqDto.class);
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("ユーザー登録情報を読み取れません", ex);
        }
        UserEntity userEntity = UserEntity.create(userReqDto.getEmail(), userReqDto.getDisplayName());
        userEntity.setUserHandle(challenge.getUserId());
        userMapper.registerUser(userEntity);
        savePasskey(registrationData, userEntity.getId());
    }

    private AuthChallengeEntity findRegistrationChallenge(String responseJSON, ChallengePurpose purpose) {
        byte[] challengeBytes;
        try {
            JsonNode response = objectMapper.readTree(responseJSON);
            byte[] clientDataJSON = Base64.getUrlDecoder().decode(
                response.path("response").path("clientDataJSON").asText()
            );
            String challenge = objectMapper.readTree(clientDataJSON).path("challenge").asText();
            if (challenge.isEmpty()) {
                throw new IllegalArgumentException("challenge がありません");
            }
            challengeBytes = Base64.getUrlDecoder().decode(challenge);
        } catch (IOException | IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "clientDataJSON の形式が正しくありません", ex);
        }

        AuthChallengeEntity challenge = authChallengeMapper.selectChallenge(challengeBytes, purpose);
        if (challenge == null) {
            throw new ChallengeVerificationException("チャレンジが見つからないか、期限切れです");
        }
        return challenge;
    }

    private RegistrationData verifyRegistrationResponse(String responseJSON, AuthChallengeEntity challenge) {
        WebAuthnManager webAuthnManager = WebAuthnManager.createNonStrictWebAuthnManager();
        ServerProperty serverProperty = new ServerProperty(
            new Origin("http://localhost:8080"),
            RP.getId(),
            new DefaultChallenge(challenge.getChallenge())
        );
        RegistrationParameters parameters = new RegistrationParameters(
            serverProperty, PUB_KEY_CRED_PATAMS, true, true
        );

        try {
            RegistrationData data = webAuthnManager.parseRegistrationResponseJSON(responseJSON);
            webAuthnManager.verify(data, parameters);
            return data;
        } catch (DataConversionException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "パスキー登録応答の形式が正しくありません", ex);
        } catch (VerificationException ex) {
            throw new ChallengeVerificationException("パスキーが正しくありません");
        }
    }

    private void consumeRegistrationChallenge(AuthChallengeEntity challenge) {
        if (authChallengeMapper.deleteChallenge(challenge.getId()) != 1) {
            throw new ChallengeVerificationException("チャレンジは既に使用されています");
        }
    }

    private void savePasskey(RegistrationData registrationData, Integer userId) {
        var authenticatorData = registrationData.getAttestationObject().getAuthenticatorData();
        var credentialData = authenticatorData.getAttestedCredentialData();
        byte[] publicKey = new ObjectConverter().getCborConverter().writeValueAsBytes(credentialData.getCOSEKey());
        PassKeyEntity passkey = PassKeyEntity.create(
            credentialData.getCredentialId(), userId, publicKey, authenticatorData.getSignCount(), "パスキー"
        );
        if (passKeysMapper.registerPassKey(passkey) != 1) {
            throw new IllegalStateException("パスキーを保存できません");
        }
    }

    /**
     * ユーザーからリクエスト時に受領したメールアドレスを元にCredentialIDと公開鍵を探す
     */
    @Transactional 
    public PublicKeyCredentialRequestOptions generateLoginChallenge(LoginReqDto loginReqDto){
        // ユーザーに検証してもらうチャレンジを生成
        Challenge challenge = new DefaultChallenge();
        byte[] challengeBytes = challenge.getValue();

        PublicKeyCredentialRequestOptions options = new PublicKeyCredentialRequestOptions(challenge, 300000L, "localhost", null, UserVerificationRequirement.REQUIRED, null);
        
        // 生成したチャレンジをDBへ保存
        Instant now = Instant.now();
        AuthChallengeEntity entity = AuthChallengeEntity.create(null, challengeBytes, ChallengePurpose.LOGIN, null, now.plus(Duration.ofMinutes(5)));
        authChallengeMapper.insertChallenge(entity);

        return options;
    }

    /**
     * サーバー側が発行したチャレンジの検証
     */
    @Transactional 
    public LoginResDto verifyLoginChallenge(String loginResponseJSON){
        // clientDataJSONからチャレンジを取り出す
        byte[] challengeBytes;
        try{
            JsonNode loginResponse = objectMapper.readTree(loginResponseJSON);
            byte[] clientDataJson = Base64.getUrlDecoder().decode(
                loginResponse.get("response").get("clientDataJSON").asText()
            );
            JsonNode clientData = objectMapper.readTree(clientDataJson);
            challengeBytes = Base64.getUrlDecoder().decode(
                clientData.get("challenge").asText()
            );
        }catch(IOException ex){
            throw new IllegalArgumentException("clientDataJSONの形式が正しくありません", ex);
        }

        // ユーザーが検証したチャレンジと、DBの"LOGIN"と一致するレコードを取得
        AuthChallengeEntity challenge = authChallengeMapper.selectChallenge(challengeBytes, ChallengePurpose.LOGIN);
        if(challenge == null){
            throw new ChallengeVerificationException("チャレンジが見つからないか、期限切れです");
        }

        // サーバーで生成したチャレンジと、クライアント側のチャレンジを検証
        WebAuthnManager webAuthnManager = WebAuthnManager.createNonStrictWebAuthnManager();
        // サーバー側の検証条件作成
        ServerProperty serverProperty = new ServerProperty(
            new Origin("http://localhost:8080"),
            "localhost",
            new DefaultChallenge(challenge.getChallenge())
        );
        // ユーザー端末から受け取ったJSONを解析
        AuthenticationData authenticationData =
            webAuthnManager.parseAuthenticationResponseJSON(loginResponseJSON);
        // credentialIdを取り出す
        byte[] credentialId = authenticationData.getCredentialId();
        // credentialIdを元にDBからパスキー情報を取得
        PassKeyEntity passKey = passKeysMapper.selectByCredentialId(credentialId);
        if(passKey == null){
            throw new ChallengeVerificationException("登録済みのパスキーが見つかりません");
        }

        ObjectConverter objectConverter = new ObjectConverter();
        // サーバーに保存してあった公開鍵を取得
        COSEKey coseKey = objectConverter.getCborConverter()
            .readValue(passKey.getPublicKey(), COSEKey.class);
        
        //　公開鍵とCredentialIdをwebauthn4jの型にまとめる
        AttestedCredentialData attestedCredentialData = new AttestedCredentialData(
            AAGUID.NULL,
            passKey.getCredentialId(),
            coseKey
        );

        // passKeyのDBから取得した情報をまとめて検証用レコードを作成
        CredentialRecord credentialRecord = new CredentialRecordImpl(
            new NoneAttestationStatement(),
            null,
            null,
            null,
            passKey.getSignCount(),
            attestedCredentialData,
            new AuthenticationExtensionsAuthenticatorOutputs<>(),
            null,
            null,
            null
        );

        AuthenticationParameters authenticationParameters = new AuthenticationParameters(
            serverProperty,
            credentialRecord,
            null,
            true,
            true
        );

        webAuthnManager.verify(authenticationData, authenticationParameters);

        // セッション管理のためのtokenを発行
        String token = sessionService.generateToken();
        // トークンの有効期限を設定
        Instant expiresAt = Instant.now().plus(Duration.ofDays(30));

        // トークンをセキュリティ向上のためハッシュ化
        try{
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(token.getBytes(StandardCharsets.UTF_8));
            String hexFormat = HexFormat.of().formatHex(bytes);
            SessionEntity sessionEntity = SessionEntity.create(
                passKey.getUserId(),
                hexFormat,
                expiresAt
            );
            sessionMapper.insertSession(sessionEntity);
        }catch(NoSuchAlgorithmException ex){
            throw new IllegalStateException("ハッシュアルゴリズムが見つかりません");
        }

        // 一度検証したチャレンジは再利用しないため、削除処理実行
        int deleteCount = authChallengeMapper.deleteChallenge(challenge.getId());
        // チャレンジが削除されたか確認
        if(deleteCount != 1){
            throw new ChallengeVerificationException("チャレンジは既に使用されています");
        }

        // 認証機から返されたカウンターを保存
        long signCount = authenticationData.getAuthenticatorData().getSignCount();
        int updatedCount = passKeysMapper.updateSignCount(credentialId, signCount);
        if(updatedCount != 1){
            throw new ChallengeVerificationException("パスキー情報の更新に失敗しました");
        }

        // ユーザーへレスポンスするDTOを設定
        LoginResDto loginResDto = new LoginResDto();
        loginResDto.setToken(token);
        loginResDto.setExpiresAt(expiresAt);
        return loginResDto;
    }

    @Transactional 
    public PublicKeyCredentialRequestOptions generateReauthChallenge(CustomUserDetails user, ReauthOptionsReqDto dto){
        // リクエストごとのチャレンジを生成
        Challenge challenge = new DefaultChallenge();
        byte[] challengeBytes = challenge.getValue();

        PublicKeyCredentialRequestOptions options = new PublicKeyCredentialRequestOptions(challenge, 300000L, "localhost", null, UserVerificationRequirement.REQUIRED, null);

        // 生成したチャレンジをDBへ保存
        Instant now = Instant.now();
        ReauthChallengeEntity entity = ReauthChallengeEntity.create(user.getUserId(), user.getSessionId(), challengeBytes, dto.getPurpose(), dto.getTargetId(), now.plus(Duration.ofMinutes(5)));
        authChallengeMapper.insertReauthChallenge(entity);

        return options;
    }

    @Transactional 
    public ReauthResDto verifyReauthChallenge(CustomUserDetails user, String reauthResponseJSON){
        // clientDataJSONからチャレンジを取り出す
        byte[] challengeBytes;
        try{
            JsonNode reauthNode = objectMapper.readTree(reauthResponseJSON);
            byte[] clientDataJson = Base64.getUrlDecoder().decode(
                reauthNode.get("response").get("clientDataJSON").asText()
            );
            JsonNode clientData = objectMapper.readTree(clientDataJson);
            challengeBytes = Base64.getUrlDecoder().decode(
                clientData.get("challenge").asText()
            );
        }catch(IOException ex){
            throw new IllegalArgumentException("clientDataJSONの形式が正しくありません");
        }

        // 受け取ったチャレンジに一致する有効な再認証レコードを取得
        ReauthChallengeEntity reauthChallengeEntity = authChallengeMapper.selectReauthChallenge(challengeBytes);
        if(reauthChallengeEntity == null){
            throw new ChallengeVerificationException("チャレンジが見つからないか、期限切れです");
        }
        if(!user.getUserId().equals(reauthChallengeEntity.getUserId())
                || !user.getSessionId().equals(reauthChallengeEntity.getSessionId())){
            throw new ChallengeVerificationException("再認証のユーザーまたはセッションが一致しません");
        }

        // サーバーで生成したチャレンジと、クライアント側のチャレンジを検証
        WebAuthnManager manager = WebAuthnManager.createNonStrictWebAuthnManager();
        ServerProperty serverProperty = new ServerProperty(
            new Origin("http://localhost:8080"),
            "localhost",
            new DefaultChallenge(reauthChallengeEntity.getChallenge())
        );
        AuthenticationData authenticationData = manager.parseAuthenticationResponseJSON(reauthResponseJSON);
        byte[] credentialId = authenticationData.getCredentialId();
        PassKeyEntity passKeyEntity = passKeysMapper.selectByCredentialId(credentialId);
        if(passKeyEntity == null){
            throw new ChallengeVerificationException("登録済みのパスキーが見つかりません");
        }
        if(!user.getUserId().equals(passKeyEntity.getUserId())){
            throw new ChallengeVerificationException("本人のパスキーではありません");
        }
        ObjectConverter objectConverter = new ObjectConverter();
        COSEKey coseKey = objectConverter.getCborConverter()
            .readValue(passKeyEntity.getPublicKey(), COSEKey.class
        );
        AttestedCredentialData attestedCredentialData = new AttestedCredentialData(
            AAGUID.NULL,
            passKeyEntity.getCredentialId(),
            coseKey
        );
        CredentialRecord credentialRecord = new CredentialRecordImpl(
            new NoneAttestationStatement(),
            null,
            null,
            null,
            passKeyEntity.getSignCount(),
            attestedCredentialData,
            new AuthenticationExtensionsAuthenticatorOutputs<>(),
            null,
            null,
            null
        );
        AuthenticationParameters authenticationParameters = new AuthenticationParameters(
            serverProperty,
            credentialRecord,
            null,
            true,
            true
        );
        manager.verify(authenticationData, authenticationParameters);

        // 一度使用した再認証チャレンジの再利用を防ぐ
        int deleteCount = authChallengeMapper.deleteReauthChallenge(reauthChallengeEntity.getId());
        if(deleteCount != 1){
            throw new ChallengeVerificationException("チャレンジは既に使用されています");
        }

        long signCount = authenticationData.getAuthenticatorData().getSignCount();
        int updatedCount = passKeysMapper.updateSignCount(credentialId, signCount);
        if(updatedCount != 1){
            throw new ChallengeVerificationException("パスキー情報の更新に失敗しました");
        }

        // 再認証トークンを発行し、DBにはハッシュのみ保存する
        String token = sessionService.generateToken();
        Instant expiresAt = Instant.now().plus(Duration.ofMinutes(5));
        String tokenHash = hashReauthToken(token);

        ReauthTokenEntity tokenEntity = ReauthTokenEntity.create(
            user.getUserId(),
            user.getSessionId(),
            tokenHash,
            reauthChallengeEntity.getPurpose(),
            reauthChallengeEntity.getTargetId(),
            expiresAt
        );
        int insertedCount = reauthTokenMapper.insertReauthToken(tokenEntity);
        if(insertedCount != 1){
            throw new IllegalStateException("再認証トークンの保存に失敗しました");
        }

        // ハッシュ化前のトークンと有効期限を返す
        ReauthResDto dto = new ReauthResDto();
        dto.setToken(token);
        dto.setExpiresAt(expiresAt);
        return dto;
    }

    private String hashReauthToken(String token) {
        try {
            // トークンはbyte配列だと文字が崩れるためハッシュ化
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("ハッシュアルゴリズムが見つかりません", ex);
        }
    }
}
