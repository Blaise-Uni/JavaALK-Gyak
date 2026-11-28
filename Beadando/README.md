# Forma–1 adatbázis – Java Spring Boot beadandó

## Futtatás helyben (XAMPP + localhost:8080)

1. XAMPP Control Panelben indítsd el a **MySQL**-t.
2. Indítsd az alkalmazást IntelliJ-ből (`BeadandoApplication`), vagy parancssorból a projekt mappájában:
   `mvn spring-boot:run` (tesztek nélküli buildhez: `mvn package -DskipTests`).
3. Nyisd meg: <http://localhost:8080>

Az első indításkor az alkalmazás magától:
- létrehozza a `forma1` adatbázist és a táblákat (`pilota`, `gp`, `eredmeny`, `users`, `message`),
- utf8mb4 kódolásra állítja a táblákat (ékezetek miatt),
- betölti az adatokat: 801 pilóta, 756 nagydíj, 2259 eredmény (`src/main/resources/data/*.tsv`),
- létrehozza a felhasználókat.

Újratöltéshez dobd el a `forma1` adatbázist (phpMyAdmin), és indítsd újra az alkalmazást.

## Belépési adatok

| Szerepkör | Felhasználó | Jelszó |
|---|---|---|
| admin | `admin` | `Admin123` |
| regisztrált látogató | `teszt` | `Teszt123` |

Regisztrálni is lehet (`/register`), az új felhasználó mindig sima regisztrált látogató.
**Élesítés előtt cseréld le az admin jelszót!**

## Menük és jogosultságok

| Menü | Ki látja |
|---|---|
| Főoldal, Adatbázis, Kapcsolat, Diagram, REST, Bejelentkezés, Regisztráció | mindenki |
| Üzenetek | bejelentkezett felhasználó |
| CRUD (pilóták kezelése) | csak admin |

## REST API (rövid)

- `GET /api/drivers`, `GET /api/drivers/{id}` – nyilvános
- `POST /api/drivers`, `PUT /api/drivers/{id}`, `DELETE /api/drivers/{id}` – admin, HTTP Basic
- `GET /api/stats/winners`, `GET /api/stats/nationalities` – a diagramhoz

cURL példák a `/rest` oldalon.

## Amit át kell írni

- Éles szerveren: adatbázis URL / felhasználó / jelszó (`spring.datasource.*`)

## Megjegyzés a témáról

Az oldal a **Bootstrap 5.3** (ingyenes, reszponzív keretrendszer, CDN-ről töltődik) alapjaira épül,
egyedi F1 stílussal (`static/css/style.css`).

## Ami még meg kell csinálni linux szerverre

- Deployment a Linux szerverre (WAR csomagolás: `<packaging>war</packaging>`,
  `SpringBootServletInitializer`, `provided` Tomcat) – a szerver Java/Tomcat verziójához igazítva.
- Dokumentáció (képernyőképek, cURL + Postman teszt, GitHub URL).
