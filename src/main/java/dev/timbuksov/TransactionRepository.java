package dev.timbuksov;

import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
  List<Transaction> findAllByOrderByDateDescIdDesc();

  List<Transaction> findByDateGreaterThanEqualAndDateLessThan(LocalDate start, LocalDate end);
}
