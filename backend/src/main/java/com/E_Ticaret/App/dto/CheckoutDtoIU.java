package com.E_Ticaret.App.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CheckoutDtoIU {
    @NotBlank
    private String addressId;
}
