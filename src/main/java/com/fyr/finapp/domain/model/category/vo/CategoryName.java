package com.fyr.finapp.domain.model.category.vo;

import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.category.exception.CategoryErrorCode;

public record CategoryName(String value) {
    private static final int MAX_LENGTH = 255;

    public CategoryName {
        if (value == null) {
            throw new ValidationException("Escribe el nombre de la categoria.", CategoryErrorCode.NAME_REQUIRED);
        }

        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            throw new ValidationException("Escribe el nombre de la categoria.", CategoryErrorCode.NAME_REQUIRED);
        }

        if (trimmed.length() > MAX_LENGTH) {
            throw new ValidationException("El nombre de la categoria no puede superar " + MAX_LENGTH + " caracteres.", CategoryErrorCode.NAME_TOO_LONG);
        }

        value = trimmed;
    }

    public static CategoryName of(String name) {
        return new CategoryName(name);
    }
}
