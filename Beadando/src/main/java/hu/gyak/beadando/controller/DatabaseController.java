package hu.gyak.beadando.controller;

import hu.gyak.beadando.repository.DriverRepository;
import hu.gyak.beadando.repository.GrandPrixRepository;
import hu.gyak.beadando.repository.ResultRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DatabaseController {
    private static final int PAGE_SIZE = 20;

    private final DriverRepository driverRepository;
    private final GrandPrixRepository grandPrixRepository;
    private final ResultRepository resultRepository;

    public DatabaseController(DriverRepository driverRepository, GrandPrixRepository grandPrixRepository,
                              ResultRepository resultRepository) {
        this.driverRepository = driverRepository;
        this.grandPrixRepository = grandPrixRepository;
        this.resultRepository = resultRepository;
    }

    @GetMapping("/database")
    public String databasePage(@RequestParam(defaultValue = "pilota") String table,
                               @RequestParam(defaultValue = "0") int page, Model model) {
        int p = Math.max(page, 0);
        String current = table;
        if ("gp".equals(table)) {
            model.addAttribute("page", grandPrixRepository.findAll(
                    PageRequest.of(p, PAGE_SIZE, Sort.by(Sort.Direction.DESC, "date"))));
        } else if ("eredmeny".equals(table)) {
            model.addAttribute("page", resultRepository.findAllWithDetails(PageRequest.of(p, PAGE_SIZE)));
        } else {
            current = "pilota";
            model.addAttribute("page", driverRepository.findAll(PageRequest.of(p, PAGE_SIZE, Sort.by("id"))));
        }
        model.addAttribute("table", current);
        return "database";
    }
}
