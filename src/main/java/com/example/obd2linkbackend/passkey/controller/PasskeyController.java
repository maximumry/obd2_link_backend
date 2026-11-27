package com.example.obd2linkbackend.passkey.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.obd2linkbackend.auth.CustomUserDetails;
import com.example.obd2linkbackend.passkey.model.dto.response.PasskeyListItemResDto;
import com.example.obd2linkbackend.passkey.service.PasskeyService;
import com.example.obd2linkbackend.passkey.service.WebAuthnService;
import com.webauthn4j.data.PublicKeyCredentialCreationOptions;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/me/passkeys")
@RequiredArgsConstructor 
public class PasskeyController {

    private final PasskeyService passkeyService;
    private final WebAuthnService webAuthnService;

    @PostMapping("/options")
    public PublicKeyCredentialCreationOptions generatePasskeyAdditionOptions(
        @AuthenticationPrincipal CustomUserDetails user,
        @RequestHeader("X-Reauth-Token") String reauthToken
    ) {
        return webAuthnService.generatePasskeyAdditionChallenge(user, reauthToken);
    }

    @PostMapping("/verify")
    public ResponseEntity<Void> verifyPasskeyAddition(
        @AuthenticationPrincipal CustomUserDetails user,
        @RequestBody String registrationResponseJSON
    ) {
        webAuthnService.verifyPasskeyAddition(user, registrationResponseJSON);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{credentialId}")
    public ResponseEntity<Void> deletePasskey(
        @AuthenticationPrincipal CustomUserDetails user,
        @PathVariable("credentialId") String credentialId,
        @RequestHeader("X-Reauth-Token") String reauthToken
    ) {
        passkeyService.deletePasskey(user, credentialId, reauthToken);
        // 再認証トークンの消費とパスキー削除をサービスに接続するまで未実装を返す
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }

    @GetMapping
    public ResponseEntity<List<PasskeyListItemResDto>> selectPassKeyByUserId(@AuthenticationPrincipal CustomUserDetails user){
        List<PasskeyListItemResDto> passkeys = passkeyService.selectPassKeyByUserId(user);
        return ResponseEntity.ok(passkeys);
    }
}
