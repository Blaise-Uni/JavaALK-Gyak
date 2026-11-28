package hu.gyak.beadando.repository;

import hu.gyak.beadando.entity.Driver;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DriverRepository extends JpaRepository<Driver, Long> {
    Page<Driver> findByNameContainingIgnoreCase(String name, Pageable pageable);

    List<Driver> findByNameContainingIgnoreCaseOrderByName(String name);

    @Query("select d.nationality, count(d) from Driver d group by d.nationality order by count(d) desc")
    List<Object[]> nationalityStats(Pageable pageable);
}
