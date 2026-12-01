package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.UserDto;
import com.E_Ticaret.App.dto.UserDtoIU;
import com.E_Ticaret.App.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = "/api/users")
public class UserController {
    private final UserService userService;

    @PostMapping()
    public UserDto createUser(@Valid @RequestBody UserDtoIU userDtoIU){
        return userService.createUser(userDtoIU);
    }

    @GetMapping(path = "/me")
    public UserDto getMe(Authentication authentication){
        return userService.findByEmail(authentication.getName());
    }

    @PutMapping(path = "/me")
    public UserDto updateUser(@Valid @RequestBody UserDtoIU userDtoIU,Authentication authentication){
        return userService.updateUser(authentication.getName(),userDtoIU);
    }
    @DeleteMapping(path = "/me")
    public void deleteMe(Authentication authentication){

        userService.deleteUser(authentication.getName());
    }

}
