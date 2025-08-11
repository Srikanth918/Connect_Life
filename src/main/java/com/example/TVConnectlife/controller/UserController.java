package com.example.TVConnectlife.controller;



import com.example.TVConnectlife.model.User;
import com.example.TVConnectlife.repo.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class UserController {
    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @GetMapping("/")
    public String loginPage(@RequestParam(value = "error", required = false) String error, Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", error);
        }
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        Model model) {

        Optional<User> user = userRepository.findByUsername(username);

        if (user.isEmpty()) {
            model.addAttribute("errorMessage", "User not found!");
            return "login";
        }

        if (!passwordEncoder.matches(password, user.get().getPassword())) {
            model.addAttribute("errorMessage", "Password mismatch!");
            return "login";
        }

        model.addAttribute("username", user.get().getUsername());
        return "welcome";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("user", new User());
        return "register";
    }

    @PostMapping("/register")
    public String register(@ModelAttribute User user, Model model) {
        if (userRepository.findByUsername(user.getUsername()) != null) {
            model.addAttribute("errorMessage", "Username already exists!");
            return "register";
        }

        if (!user.getEmail().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            model.addAttribute("errorMessage", "Invalid email format!");
            return "register";
        }

        if (user.getMobile() == null || !user.getMobile().matches("\\d{10}")) {
            model.addAttribute("errorMessage", "Mobile number must be 10 digits!");
            return "register";
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/?success=Registration successful! Please login.";
    }

}

