package dev.timbuksov;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:finance-test")
@AutoConfigureMockMvc
class FinanceApiTest {
  @Autowired MockMvc mvc;

  @Test
  void summaryIncludesOnlyTheRequestedMonth() throws Exception {
    add("2026-01-31", 10, "EXPENSE");
    add("2026-02-01", 20, "EXPENSE");
    add("2026-02-15", 70, "INCOME");
    add("2026-02-28", 30, "EXPENSE");
    add("2026-03-01", 40, "EXPENSE");

    mvc.perform(get("/api/summary").param("month", "2026-02"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.income").value(70))
        .andExpect(jsonPath("$.expenses").value(50))
        .andExpect(jsonPath("$.balance").value(20))
        .andExpect(jsonPath("$.byCategory.Food").value(50));
  }

  @ParameterizedTest
  @ValueSource(strings = {"2026-13", "2026-2", ""})
  void invalidMonthReturnsBadRequest(String month) throws Exception {
    mvc.perform(get("/api/summary").param("month", month))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.error").value("Use a valid YYYY-MM"));
  }

  @Test
  void missingTransactionReturnsNotFound() throws Exception {
    mvc.perform(delete("/api/transactions/{id}", Long.MAX_VALUE))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.error").value("Not found"));
  }

  private void add(String date, int amount, String kind) throws Exception {
    mvc.perform(
            post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {"description":"Example","category":"Food","amount":%d,"date":"%s","kind":"%s"}
                    """
                        .formatted(amount, date, kind)))
        .andExpect(status().isCreated());
  }
}
