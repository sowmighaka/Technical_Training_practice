package com.example.queueless.controller;

import com.example.queueless.dto.RegisterRequest;
import com.example.queueless.service.UserService;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/relogin")
    public String relogin(HttpSession session, RedirectAttributes ra) {
        session.invalidate();
        ra.addFlashAttribute("success",
                "Organisation registered! Please log in again to access your dashboard.");
        return "redirect:/login";
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("registerRequest", new RegisterRequest());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @Valid @ModelAttribute("registerRequest") RegisterRequest request,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes,
            Model model) {

        // If validation annotations failed, return to form with errors shown
        if (bindingResult.hasErrors()) {
            return "register";
        }

        try {
            userService.registerCustomer(request);
            redirectAttributes.addFlashAttribute(
                    "success", "Account created successfully! Please log in.");
            return "redirect:/login";

        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            return "register";
        }
    }
}
