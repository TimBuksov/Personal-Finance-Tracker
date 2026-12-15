package dev.timbuksov;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class FinanceController {
  private static final String INVALID_MONTH = "Use a valid YYYY-MM";

  private final TransactionRepository transactions;

  public FinanceController(TransactionRepository transactions) {
    this.transactions = transactions;
  }

  record TransactionRequest(
      @NotBlank String description,
      @NotBlank String category,
      @NotNull @DecimalMin("0.01") BigDecimal amount,
      @NotNull LocalDate date,
      @NotNull Transaction.Kind kind) {
    void applyTo(Transaction transaction) {
      transaction.description = description;
      transaction.category = category;
      transaction.amount = amount;
      transaction.date = date;
      transaction.kind = kind;
    }
  }

  record Summary(
      BigDecimal income,
      BigDecimal expenses,
      BigDecimal balance,
      Map<String, BigDecimal> byCategory) {}

  @GetMapping("/transactions")
  public List<Transaction> list() {
    return transactions.findAllByOrderByDateDescIdDesc();
  }

  @PostMapping("/transactions")
  @ResponseStatus(HttpStatus.CREATED)
  public Transaction add(@Valid @RequestBody TransactionRequest request) {
    Transaction transaction = new Transaction();
    request.applyTo(transaction);
    return transactions.save(transaction);
  }

  @PutMapping("/transactions/{id}")
  public Transaction edit(@PathVariable Long id, @Valid @RequestBody TransactionRequest request) {
    Transaction transaction =
        transactions
            .findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found"));
    request.applyTo(transaction);
    return transactions.save(transaction);
  }

  @DeleteMapping("/transactions/{id}")
  @ResponseStatus(HttpStatus.NO_CONTENT)
  public void delete(@PathVariable Long id) {
    if (!transactions.existsById(id)) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Not found");
    }
    transactions.deleteById(id);
  }

  @GetMapping("/summary")
  public Summary summary(@RequestParam(required = false) String month) {
    BigDecimal income = BigDecimal.ZERO;
    BigDecimal expenses = BigDecimal.ZERO;
    Map<String, BigDecimal> byCategory = new TreeMap<>();
    for (Transaction transaction : findTransactions(month)) {
      if (transaction.kind == Transaction.Kind.INCOME) {
        income = income.add(transaction.amount);
      } else {
        expenses = expenses.add(transaction.amount);
        byCategory.merge(transaction.category, transaction.amount, BigDecimal::add);
      }
    }
    return new Summary(income, expenses, income.subtract(expenses), byCategory);
  }

  private List<Transaction> findTransactions(String month) {
    if (month == null) {
      return transactions.findAll();
    }
    if (!month.matches("[0-9]{4}-[0-9]{2}")) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_MONTH);
    }

    YearMonth period;
    try {
      period = YearMonth.parse(month);
    } catch (DateTimeParseException exception) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, INVALID_MONTH, exception);
    }
    return transactions.findByDateGreaterThanEqualAndDateLessThan(
        period.atDay(1), period.plusMonths(1).atDay(1));
  }
}
