package hu.gyak.beadando.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "eredmeny")
public class Result {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "datum", nullable = false)
    private GrandPrix grandPrix;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pilotaaz", nullable = false)
    private Driver driver;

    /** Üres (null), ha a versenyző nem ért célba. */
    @Column(name = "helyezes")
    private Short placement;

    /** A kiesés oka; üres, ha célba ért. */
    @Column(name = "hiba")
    private String retirement;

    @Column(name = "csapat")
    private String team;

    @Column(name = "tipus", nullable = false)
    private String carType;

    @Column(name = "motor", nullable = false)
    private String engineType;

    public Result() {
    }

    public Long getId() { return id; }
    public GrandPrix getGrandPrix() { return grandPrix; }
    public void setGrandPrix(GrandPrix grandPrix) { this.grandPrix = grandPrix; }
    public Driver getDriver() { return driver; }
    public void setDriver(Driver driver) { this.driver = driver; }
    public Short getPlacement() { return placement; }
    public void setPlacement(Short placement) { this.placement = placement; }
    public String getRetirement() { return retirement; }
    public void setRetirement(String retirement) { this.retirement = retirement; }
    public String getTeam() { return team; }
    public void setTeam(String team) { this.team = team; }
    public String getCarType() { return carType; }
    public void setCarType(String carType) { this.carType = carType; }
    public String getEngineType() { return engineType; }
    public void setEngineType(String engineType) { this.engineType = engineType; }
}
