package com.example.demo.user;

import com.example.demo.validation.PasswordMatches;
import com.example.demo.validation.ValidEmail;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@PasswordMatches
public class UserDto {
    @NotNull
    @NotEmpty
    String name;
    
    @ValidEmail
    @NotNull
    @NotEmpty
    String email;
    
    @NotNull
    @NotEmpty
    String password;
    String matchingPassword;
}
