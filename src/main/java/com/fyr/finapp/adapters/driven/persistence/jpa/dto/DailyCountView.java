package com.fyr.finapp.adapters.driven.persistence.jpa.dto;

import java.time.LocalDate;

public interface DailyCountView {
    LocalDate getDay();

    long getTotal();
}
