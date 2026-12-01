package com.E_Ticaret.App.controller;

import com.E_Ticaret.App.dto.LoginDtoIU;
import com.E_Ticaret.App.dto.LoginResponseDto;
import com.E_Ticaret.App.dto.UserDto;
import com.E_Ticaret.App.service.JwtService;
import com.E_Ticaret.App.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;

    @PostMapping("/login")
    public LoginResponseDto  login(@Valid @RequestBody LoginDtoIU loginDtoIU){
        UserDto user = userService.login(loginDtoIU);
        String token = jwtService.generateToken(user.getEmail());
        return new LoginResponseDto(token,user);
    }
    @GetMapping("/me")
    public String me(Authentication authentication) {

        return authentication.getName()+ " - "+authentication.getAuthorities();
    }
}
