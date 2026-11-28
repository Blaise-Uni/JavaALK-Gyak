package hu.gyak.beadando.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Entity
@Table(name = "pilota")
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "az")
    private Long id;

    @NotBlank(message = "A név megadása kötelező")
    @Size(max = 100, message = "A név legfeljebb 100 karakter lehet")
    @Column(name = "nev", nullable = false)
    private String name;

    @NotBlank(message = "A nem megadása kötelező")
    @Pattern(regexp = "[FN]", message = "A nem F (férfi) vagy N (nő) lehet")
    @Column(name = "nem", nullable = false, length = 1)
    private String gender;

    @Past(message = "A születési dátum a múltban kell legyen")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Column(name = "szuldat")
    private LocalDate dateOfBirth;

    @NotBlank(message = "A nemzetiség megadása kötelező")
    @Size(max = 50, message = "A nemzetiség legfeljebb 50 karakter lehet")
    @Column(name = "nemzet", nullable = false)
    private String nationality;

    public Driver() {
    }

    public Driver(String name, String gender, LocalDate dateOfBirth, String nationality) {
        this.name = name;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
        this.nationality = nationality;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public void setDateOfBirth(LocalDate dateOfBirth) { this.dateOfBirth = dateOfBirth; }
    public String getNationality() { return nationality; }
    public void setNationality(String nationality) { this.nationality = nationality; }
}
