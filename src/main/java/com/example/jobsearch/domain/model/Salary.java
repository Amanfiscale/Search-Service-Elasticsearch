package com.example.jobsearch.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Salary {
    private Integer min;
    private Integer max;
    private String currency;

    public static Salary of(Integer min, Integer max, String currency) {
        return Salary.builder()
                .min(min)
                .max(max)
                .currency(currency)
                .build();
    }

    public static Salary rub(Integer min, Integer max) {
        return of(min, max, "RUB");
    }
}
