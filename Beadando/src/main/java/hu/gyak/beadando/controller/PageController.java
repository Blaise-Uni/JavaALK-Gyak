package hu.gyak.beadando.controller;

import hu.gyak.beadando.repository.DriverRepository;
import hu.gyak.beadando.repository.GrandPrixRepository;
import hu.gyak.beadando.repository.ResultRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {
    private final DriverRepository driverRepository;
    private final GrandPrixRepository grandPrixRepository;
    private final ResultRepository resultRepository;

    public PageController(DriverRepository driverRepository, GrandPrixRepository grandPrixRepository,
                          ResultRepository resultRepository) {
        this.driverRepository = driverRepository;
        this.grandPrixRepository = grandPrixRepository;
        this.resultRepository = resultRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("driverCount", driverRepository.count());
        model.addAttribute("gpCount", grandPrixRepository.count());
        model.addAttribute("resultCount", resultRepository.count());
        return "home";
    }

    @GetMapping("/diagram")
    public String diagram() {
        return "diagram";
    }

    @GetMapping("/rest")
    public String rest() {
        return "rest";
    }
}
