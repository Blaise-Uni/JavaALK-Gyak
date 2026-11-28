package hu.gyak.beadando.form;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ContactForm {
    @NotBlank(message = "A név megadása kötelező")
    @Size(max = 100, message = "A név legfeljebb 100 karakter lehet")
    private String name;

    @NotBlank(message = "Az e-mail cím megadása kötelező")
    @Email(message = "Érvénytelen e-mail cím")
    @Size(max = 150, message = "Az e-mail cím legfeljebb 150 karakter lehet")
    private String email;

    @NotBlank(message = "A tárgy megadása kötelező")
    @Size(max = 150, message = "A tárgy legfeljebb 150 karakter lehet")
    private String subject;

    @NotBlank(message = "Az üzenet megadása kötelező")
    @Size(min = 10, max = 2000, message = "Az üzenet 10 és 2000 karakter közötti legyen")
    private String content;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
