package com.finpulse.expense.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Event published when an expense is created.
 * This event is sent to Kafka for notification processing.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseCreatedEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @JsonProperty("expense_id")
    private Long expenseId;

    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("category_id")
    private Long categoryId;

    @JsonProperty("category_name")
    private String categoryName;

    @JsonProperty("amount")
    private BigDecimal amount;

    @JsonProperty("description")
    private String description;

    @JsonProperty("source")
    private String source;

    @JsonProperty("expense_date")
    private LocalDate expenseDate;

    @JsonProperty("created_at")
    private String createdAt;
}
