package com.example.demo.user;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.exceptions.UserAlreadyExistException;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    @Autowired
    UserStorage userRepository;
    @Autowired
    UserMatcher userMatcher;

    @Override
    public UserDto getUser(long userId) {
        return new UserDto();
    }

    @Override
    public User registerUserAccount(UserDto userDto) throws UserAlreadyExistException {
        if (!existiertEmail(userDto.getEmail())) {
            throw new UserAlreadyExistException("User exists with email " + userDto.getEmail());
        }
        User user = userMatcher.matchUser(userDto);
        userRepository.save(user);
        log.debug("User {} registered successfully", user.getEmail());
        return user;
    }

    private boolean existiertEmail(String email) {
        return userRepository.findByEmail(email) != null;
    }
}


