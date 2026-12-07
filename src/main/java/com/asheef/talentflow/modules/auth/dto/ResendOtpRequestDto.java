package com.asheef.talentflow.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter 
public class ResendOtpRequestDto {
    
    @NotBlank (message = "Identifier is required")
    @Email (message = "Invalid email format")
    private String email;
}
