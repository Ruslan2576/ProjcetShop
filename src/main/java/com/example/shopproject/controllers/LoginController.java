package com.example.shopproject.controllers;

import com.example.shopproject.dto.PasswordDTO;
import com.example.shopproject.dto.UserCreateDTO;
import com.example.shopproject.services.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class LoginController {
    private final UserService userService;
    @GetMapping("/login")
    public String login() {
        return "login";
    }


    @GetMapping("/registration")
    public String registration(Model model) {
        model.addAttribute("user", new UserCreateDTO());
        return "registration";
    }

    @PostMapping("/create-user")
    public String create(@Valid @ModelAttribute("user")  UserCreateDTO user, BindingResult bd, Model model) {
        if (!user.getPassword().equals(user.getConfirmPassword())) {
            bd.rejectValue("confirmPassword", "error.confirmPassowrd", "Пароли не совпадают");
        }

        if (bd.hasErrors()) {
            return "registration";
        }

        userService.createUser(user);

        model.addAttribute("username", user.getUsername());
        return "success-user-creation";
    }
}
