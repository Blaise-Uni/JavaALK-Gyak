package hu.gyak.beadando.controller;

import hu.gyak.beadando.entity.Driver;
import hu.gyak.beadando.repository.DriverRepository;
import hu.gyak.beadando.repository.ResultRepository;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RESTful API a pilótákhoz + statisztikák a diagramhoz.
 * GET: nyilvános. POST / PUT / DELETE: ADMIN (HTTP Basic).
 */
@RestController
@RequestMapping("/api")
public class ApiController {
    private final DriverRepository driverRepository;
    private final ResultRepository resultRepository;

    public ApiController(DriverRepository driverRepository, ResultRepository resultRepository) {
        this.driverRepository = driverRepository;
        this.resultRepository = resultRepository;
    }

    @GetMapping("/drivers")
    public List<Driver> list(@RequestParam(defaultValue = "") String name) {
        return driverRepository.findByNameContainingIgnoreCaseOrderByName(name.trim());
    }

    @GetMapping("/drivers/{id}")
    public ResponseEntity<Driver> get(@PathVariable Long id) {
        return driverRepository.findById(id).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/drivers")
    public ResponseEntity<Driver> create(@Valid @RequestBody Driver driver) {
        driver.setId(null);
        Driver saved = driverRepository.save(driver);
        return ResponseEntity.created(URI.create("/api/drivers/" + saved.getId())).body(saved);
    }

    @PutMapping("/drivers/{id}")
    public ResponseEntity<Driver> update(@PathVariable Long id, @Valid @RequestBody Driver driver) {
        if (!driverRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        driver.setId(id);
        return ResponseEntity.ok(driverRepository.save(driver));
    }

    @DeleteMapping("/drivers/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (!driverRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        if (resultRepository.existsByDriverId(id)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        driverRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // --- Statisztikák a Diagram menühöz ---

    @GetMapping("/stats/winners")
    public List<Map<String, Object>> winners() {
        return toPairs(resultRepository.topWinners(PageRequest.of(0, 10)));
    }

    @GetMapping("/stats/nationalities")
    public List<Map<String, Object>> nationalities() {
        return toPairs(driverRepository.nationalityStats(PageRequest.of(0, 8)));
    }

    private static List<Map<String, Object>> toPairs(List<Object[]> rows) {
        return rows.stream().map(r -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("label", r[0]);
            m.put("value", ((Number) r[1]).longValue());
            return m;
        }).toList();
    }
}
