package com.example.shopproject.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.web.bind.annotation.GetMapping;

@Getter
@Setter
public class PasswordDTO {

    @NotBlank
    private String password;

    @NotBlank
    private String confirmPassword;
}
