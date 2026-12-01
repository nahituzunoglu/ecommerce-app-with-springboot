package com.E_Ticaret.App.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CategoryDtoIU {
    @NotBlank
    private String name;
}
