package hu.bme.fastfashion.data.repository;

import hu.bme.fastfashion.data.entity.Trend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface TrendRepository extends JpaRepository<Trend, Long> {

    // Minden trend, ami egy adott napra érvényes (start..end között)
    @Query("""
        SELECT t FROM Trend t
        WHERE :today BETWEEN t.trendStart AND t.trendEnd
        ORDER BY t.id DESC
        """)
    List<Trend> findTrendsForDate(LocalDate today);

    // Minden trend, ami pontosan ugyanarra a hétfő–vasárnap intervallumra vonatkozik
    @Query("""
        SELECT t FROM Trend t
        WHERE t.trendStart = :start AND t.trendEnd = :end
        """)
    List<Trend> findTrendsForWeek(LocalDate start, LocalDate end);
}
