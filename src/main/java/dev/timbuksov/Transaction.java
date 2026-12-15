package dev.timbuksov;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "transactions")
public class Transaction {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  public Long id;

  @NotBlank public String description;
  @NotBlank public String category;

  @NotNull
  @DecimalMin("0.01")
  @Column(precision = 12, scale = 2)
  public BigDecimal amount;

  @NotNull public LocalDate date;

  @NotNull
  @Enumerated(EnumType.STRING)
  public Kind kind;

  public enum Kind {
    INCOME,
    EXPENSE
  }
}
