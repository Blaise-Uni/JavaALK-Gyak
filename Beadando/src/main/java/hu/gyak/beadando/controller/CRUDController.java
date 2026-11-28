package hu.gyak.beadando.controller;

import hu.gyak.beadando.entity.Driver;
import hu.gyak.beadando.repository.DriverRepository;
import hu.gyak.beadando.repository.ResultRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

/** Pilóták CRUD kezelése - csak ADMIN szerepkörnek (lásd WebSecurityConfig). */
@Controller
@RequestMapping("/crud")
public class CRUDController {
    private static final int PAGE_SIZE = 20;

    private final DriverRepository driverRepository;
    private final ResultRepository resultRepository;

    public CRUDController(DriverRepository driverRepository, ResultRepository resultRepository) {
        this.driverRepository = driverRepository;
        this.resultRepository = resultRepository;
    }

    // READ
    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("page", driverRepository.findByNameContainingIgnoreCase(
                q.trim(), PageRequest.of(Math.max(page, 0), PAGE_SIZE, Sort.by("id"))));
        model.addAttribute("q", q.trim());
        return "crud";
    }

    // CREATE
    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("driver", new Driver());
        model.addAttribute("title", "Új pilóta felvétele");
        model.addAttribute("action", "/crud/create");
        return "crud/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("driver") Driver driver, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("title", "Új pilóta felvétele");
            model.addAttribute("action", "/crud/create");
            return "crud/form";
        }
        driver.setId(null);
        driverRepository.save(driver);
        redirect.addFlashAttribute("success", "A pilóta felvétele sikerült.");
        return "redirect:/crud";
    }

    // UPDATE
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        Optional<Driver> driver = driverRepository.findById(id);
        if (driver.isEmpty()) {
            redirect.addFlashAttribute("error", "A pilóta nem található.");
            return "redirect:/crud";
        }
        model.addAttribute("driver", driver.get());
        model.addAttribute("title", "Pilóta szerkesztése");
        model.addAttribute("action", "/crud/edit/" + id);
        return "crud/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id, @Valid @ModelAttribute("driver") Driver driver,
                       BindingResult result, Model model, RedirectAttributes redirect) {
        if (!driverRepository.existsById(id)) {
            redirect.addFlashAttribute("error", "A pilóta nem található.");
            return "redirect:/crud";
        }
        if (result.hasErrors()) {
            model.addAttribute("title", "Pilóta szerkesztése");
            model.addAttribute("action", "/crud/edit/" + id);
            return "crud/form";
        }
        driver.setId(id);
        driverRepository.save(driver);
        redirect.addFlashAttribute("success", "A módosítás sikerült.");
        return "redirect:/crud";
    }

    // DELETE (POST, hogy CSRF-védett legyen)
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        if (!driverRepository.existsById(id)) {
            redirect.addFlashAttribute("error", "A pilóta nem található.");
        } else if (resultRepository.existsByDriverId(id)) {
            redirect.addFlashAttribute("error",
                    "A pilóta nem törölhető, mert vannak hozzá tartozó versenyeredmények.");
        } else {
            driverRepository.deleteById(id);
            redirect.addFlashAttribute("success", "A pilóta törölve.");
        }
        return "redirect:/crud";
    }
}
