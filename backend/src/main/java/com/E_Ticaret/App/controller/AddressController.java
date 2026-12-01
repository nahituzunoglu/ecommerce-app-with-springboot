package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.AddressDto;
import com.E_Ticaret.App.dto.AddressDtoIU;
import com.E_Ticaret.App.service.AddressService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(path = "/api/addresses")
@RequiredArgsConstructor
public class AddressController {
    private final AddressService addressService;

    @PostMapping
    public AddressDto addAddress(@Valid @RequestBody AddressDtoIU addressDtoIU, Authentication authentication){
        return addressService.addAddress(authentication.getName(),addressDtoIU);
    }

    @GetMapping
    public List<AddressDto> getMyAddresses(Authentication authentication){
        return addressService.getMyAddresses(authentication.getName());
    }

    @DeleteMapping(path = "{id}")
    public void deleteAddress(@PathVariable String id,Authentication authentication){
        addressService.deleteAddress(authentication.getName(),id);
    }
}
