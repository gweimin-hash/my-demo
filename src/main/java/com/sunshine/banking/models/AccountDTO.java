package com.sunshine.banking.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDTO {
    private Long accountId;
    private String accountNumber;
    private BigDecimal balance;
    private float rate;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private List<StatementDTO> statements;
}
