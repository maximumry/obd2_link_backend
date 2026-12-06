package com.example.obd2linkbackend.user.model.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UpdateDisplayNameReqDto {

    @NotBlank(message = "ユーザー名は必須です")
    @Size(max = 64, message = "ユーザー名は64文字以内で入力して下さい")
    private String displayName;
}
