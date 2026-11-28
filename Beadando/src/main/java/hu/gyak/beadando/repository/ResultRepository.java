package hu.gyak.beadando.repository;

import hu.gyak.beadando.entity.Result;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {

    @Query(value = "select r from Result r join fetch r.driver join fetch r.grandPrix g order by g.date desc, r.id",
            countQuery = "select count(r) from Result r")
    Page<Result> findAllWithDetails(Pageable pageable);

    @Query("select d.name, count(r) from Result r join r.driver d where r.placement = 1 "
            + "group by d.id, d.name order by count(r) desc, d.name")
    List<Object[]> topWinners(Pageable pageable);

    boolean existsByDriverId(Long driverId);
}
