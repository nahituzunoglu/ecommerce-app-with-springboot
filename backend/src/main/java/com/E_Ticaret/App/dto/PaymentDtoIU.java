package com.E_Ticaret.App.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentDtoIU {
    @NotBlank
    @Size(min = 16,max = 16)
    private String cardNumber;
}
