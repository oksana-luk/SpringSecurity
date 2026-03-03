package com.example.demo.user;

public interface UserService {
    
    UserDto getUser(long userId);

    User registerUserAccount(UserDto userDto);    
}
