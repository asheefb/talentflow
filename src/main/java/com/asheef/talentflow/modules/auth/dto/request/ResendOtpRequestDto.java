package com.asheef.talentflow.modules.auth.dto.request;

import com.asheef.talentflow.modules.verification.enums.OtpPurpose;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ResendOtpRequestDto {

    @NotBlank(message = "Identifier is required")
    @Email(message = "Invalid email format")
    private String email;

    @NotNull(message = "Otp Purpose is required")
    private OtpPurpose otpPurpose;
}
