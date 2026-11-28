package hu.gyak.beadando.service;

import hu.gyak.beadando.entity.User;
import hu.gyak.beadando.repository.DriverRepository;
import hu.gyak.beadando.repository.GrandPrixRepository;
import hu.gyak.beadando.repository.ResultRepository;
import hu.gyak.beadando.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Első indításkor: UTF-8-ra állítja a táblákat, létrehozza az admin és teszt felhasználót,
 * és betölti a Forma-1 adatokat a src/main/resources/data/*.tsv fájlokból.
 * Csak akkor tölt, ha a megfelelő tábla üres.
 */
@Component
public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DriverRepository driverRepository;
    private final GrandPrixRepository grandPrixRepository;
    private final ResultRepository resultRepository;
    private final JdbcTemplate jdbc;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           DriverRepository driverRepository, GrandPrixRepository grandPrixRepository,
                           ResultRepository resultRepository, JdbcTemplate jdbc) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.driverRepository = driverRepository;
        this.grandPrixRepository = grandPrixRepository;
        this.resultRepository = resultRepository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) throws Exception {
        for (String table : List.of("users", "message", "pilota", "gp", "eredmeny")) {
            ensureUtf8(table);
        }
        seedUsers();
        if (driverRepository.count() == 0) {
            importDrivers();
        }
        if (grandPrixRepository.count() == 0) {
            importGrandPrix();
        }
        if (resultRepository.count() == 0) {
            importResults();
        }
    }

    private void ensureUtf8(String table) {
        try {
            List<String> collations = jdbc.queryForList(
                    "SELECT TABLE_COLLATION FROM information_schema.TABLES "
                            + "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?", String.class, table);
            if (!collations.isEmpty() && collations.get(0) != null && !collations.get(0).startsWith("utf8mb4")) {
                log.info("A(z) {} tábla karakterkódolása {}, átállítás utf8mb4-re", table, collations.get(0));
                jdbc.execute("ALTER TABLE " + table + " CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
        } catch (Exception e) {
            log.warn("A(z) {} tábla kódolását nem sikerült ellenőrizni: {}", table, e.getMessage());
        }
    }

    private void seedUsers() {
        if (userRepository.findByUsername("admin").isEmpty()) {
            userRepository.save(new User("admin", passwordEncoder.encode("Admin123"), "ADMIN"));
            log.info("Admin felhasználó létrehozva: admin / Admin123");
        }
        if (userRepository.findByUsername("teszt").isEmpty()) {
            userRepository.save(new User("teszt", passwordEncoder.encode("Teszt123"), "USER"));
            log.info("Teszt felhasználó létrehozva: teszt / Teszt123");
        }
    }

    private void importDrivers() throws IOException {
        List<String[]> rows = readTsv("data/pilota.tsv");
        List<Object[]> batch = new ArrayList<>();
        for (String[] r : rows) {
            batch.add(new Object[]{Long.valueOf(r[0]), r[1], r[2], date(r[3]), r[4]});
        }
        jdbc.batchUpdate("INSERT INTO pilota (az, nev, nem, szuldat, nemzet) VALUES (?, ?, ?, ?, ?)", batch,
                new int[]{Types.BIGINT, Types.VARCHAR, Types.VARCHAR, Types.DATE, Types.VARCHAR});
        log.info("Betöltve: {} pilóta", batch.size());
    }

    private void importGrandPrix() throws IOException {
        List<String[]> rows = readTsv("data/gp.tsv");
        List<Object[]> batch = new ArrayList<>();
        for (String[] r : rows) {
            batch.add(new Object[]{date(r[0]), r[1], r[2]});
        }
        jdbc.batchUpdate("INSERT INTO gp (datum, nev, helyszin) VALUES (?, ?, ?)", batch,
                new int[]{Types.DATE, Types.VARCHAR, Types.VARCHAR});
        log.info("Betöltve: {} nagydíj", batch.size());
    }

    private void importResults() throws IOException {
        List<String[]> rows = readTsv("data/eredmeny.tsv");
        List<Object[]> batch = new ArrayList<>();
        for (String[] r : rows) {
            batch.add(new Object[]{date(r[0]), Long.valueOf(r[1]), r[2].isEmpty() ? null : Short.valueOf(r[2]),
                    blankToNull(r[3]), blankToNull(r[4]), r[5], r[6]});
        }
        jdbc.batchUpdate("INSERT INTO eredmeny (datum, pilotaaz, helyezes, hiba, csapat, tipus, motor) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)", batch,
                new int[]{Types.DATE, Types.BIGINT, Types.SMALLINT, Types.VARCHAR, Types.VARCHAR,
                        Types.VARCHAR, Types.VARCHAR});
        log.info("Betöltve: {} eredmény", batch.size());
    }

    private static Date date(String s) {
        return (s == null || s.isBlank()) ? null : Date.valueOf(s);
    }

    private static String blankToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }

    private List<String[]> readTsv(String path) throws IOException {
        List<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new ClassPathResource(path).getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            boolean header = true;
            while ((line = br.readLine()) != null) {
                if (header) {
                    header = false;
                    continue;
                }
                if (line.isBlank()) {
                    continue;
                }
                rows.add(line.split("\t", -1));
            }
        }
        return rows;
    }
}
