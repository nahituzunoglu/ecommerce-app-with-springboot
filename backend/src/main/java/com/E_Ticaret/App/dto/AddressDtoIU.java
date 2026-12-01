package com.E_Ticaret.App.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AddressDtoIU {
    @NotBlank
    private String title;
    @NotBlank
    private String city;
    @NotBlank
    private String district;
    @NotBlank
    private String fullAddress;
    @NotBlank
    private String phone;
}
