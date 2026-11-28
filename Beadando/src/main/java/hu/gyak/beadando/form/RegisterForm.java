package hu.gyak.beadando.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {
    @NotBlank(message = "A felhasználónév megadása kötelező")
    @Size(min = 3, max = 30, message = "A felhasználónév 3 és 30 karakter közötti legyen")
    private String username;

    @NotBlank(message = "A jelszó megadása kötelező")
    @Size(min = 6, max = 64, message = "A jelszó 6 és 64 karakter közötti legyen")
    private String password;

    @NotBlank(message = "A jelszó megerősítése kötelező")
    private String passwordConfirm;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getPasswordConfirm() { return passwordConfirm; }
    public void setPasswordConfirm(String passwordConfirm) { this.passwordConfirm = passwordConfirm; }
}
