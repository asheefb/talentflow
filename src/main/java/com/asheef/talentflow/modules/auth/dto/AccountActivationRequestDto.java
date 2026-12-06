package com.asheef.talentflow.modules.auth.dto;

import com.asheef.talentflow.modules.verification.enums.OtpPurpose;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AccountActivationRequestDto {

    @NotBlank(message = "Identifier is required")
    private String identifier;

    @NotBlank(message = "OTP is required")
    private String otp;

    @NotBlank(message = "OTP purpose is required")
    private OtpPurpose otpPurpose = OtpPurpose.EMAIL_VERIFICATION;
}
