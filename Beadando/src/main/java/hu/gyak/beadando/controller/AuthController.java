package hu.gyak.beadando.controller;

import hu.gyak.beadando.entity.User;
import hu.gyak.beadando.form.RegisterForm;
import hu.gyak.beadando.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result) {
        if (!result.hasFieldErrors("password") && !result.hasFieldErrors("passwordConfirm")
                && !form.getPassword().equals(form.getPasswordConfirm())) {
            result.rejectValue("passwordConfirm", "mismatch", "A két jelszó nem egyezik");
        }
        if (!result.hasFieldErrors("username") && userRepository.findByUsername(form.getUsername()).isPresent()) {
            result.rejectValue("username", "taken", "Ez a felhasználónév már foglalt");
        }
        if (result.hasErrors()) {
            return "register";
        }
        // Új regisztráló mindig sima "regisztrált látogató" (USER) szerepkört kap.
        userRepository.save(new User(form.getUsername(), passwordEncoder.encode(form.getPassword()), "USER"));
        return "redirect:/login?registered";
    }
}
