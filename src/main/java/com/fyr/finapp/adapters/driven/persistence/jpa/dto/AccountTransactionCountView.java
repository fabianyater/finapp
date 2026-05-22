package com.fyr.finapp.adapters.driven.persistence.jpa.dto;

import java.util.UUID;

public interface AccountTransactionCountView {
    UUID getAccountId();

    long getTotal();
}
