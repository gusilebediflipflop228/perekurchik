package org.example.Repository;
import org.example.entity.Enums.BreakStatus;
import org.example.entity.Enums.BreakType;
import org.example.entity.SmokeBreak;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BreakRepository extends JpaRepository<SmokeBreak, Long> {

    // Найти активные перекуры
    List<SmokeBreak> findByStatus(BreakStatus status);

    // Найти перекуры по типу
    List<SmokeBreak> findByType(BreakType type);

    // Найти перекуры, которые ещё не начались
    List<SmokeBreak> findByStartTimeAfter(LocalDateTime time);

    // Найти перекуры создателя
    List<SmokeBreak> findByCreatorId(Long creatorId);
}