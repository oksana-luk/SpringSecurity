package com.example.demo.user;

import java.util.Set;

import org.springframework.stereotype.Component;

import io.micrometer.common.lang.NonNull;

@Component
public class UserMatcher {

    @NonNull
    public User matchUser(UserDto userDto) {
        User user = new User();
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPassword(userDto.getPassword());
        user.setRoles(Set.of(Role.USER));
        return user;
    }    
}
