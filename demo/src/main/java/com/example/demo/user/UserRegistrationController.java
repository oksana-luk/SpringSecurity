package com.example.demo.user;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.WebRequest;

import com.example.demo.exceptions.UserAlreadyExistException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;

@Slf4j
@RestController
@RequestMapping("/user/registration")
public class UserRegistrationController {
    private final UserService userService;

    @Autowired
    public UserRegistrationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showRegistrationForm(WebRequest request, Model model) {
        UserDto userDto = new UserDto();
        model.addAttribute("user", userDto);
        return "registration";
    }
    
    @PostMapping
    public String registerUserAccount(
        @ModelAttribute("user") @Valid UserDto userDto,
         HttpServletRequest request,
         Errors errors,
         Model model) {

            if(errors.hasErrors()) {
                return "registration";
            }
            try{
                userService.registerUserAccount(userDto);
            } catch (UserAlreadyExistException ex) {
                model.addAttribute("message", "An account for that username/email already exists.");
                return "registration";
            }
            return "redirect:/login";    
    }
}
