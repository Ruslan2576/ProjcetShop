package com.example.shopproject.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.CreditCardNumber;

@Getter
@Setter
public class PaymentDTO {

    @NotBlank(message = "Введите номер карты")
    @CreditCardNumber(ignoreNonDigitCharacters = true, message = "Неверный номер карты")
    private String cardNumber;

    @NotBlank(message = "Введите срок действия")
    @Pattern(regexp = "\\d{2}/\\d{2}", message = "Формат: MM/YY")
    private String expiry;

    @NotBlank(message = "Введите CVV")
    @Pattern(regexp = "\\d{3}", message = "CVV — 3 цифры")
    private String cvv;

    @NotBlank(message = "Укажите имя владельца")
    private String cardHolder;
}