package hu.gyak.beadando.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Minden oldalon elérhetővé teszi a lábléc készítő-listáját. */
@ControllerAdvice
public class GlobalModelAttributes {
    @Value("${app.authors}")
    private String authors;

    @ModelAttribute("authors")
    public String authors() {
        return authors;
    }
}
