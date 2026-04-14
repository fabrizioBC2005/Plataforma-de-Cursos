package com.plataforma.cursos.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PhoneValidator implements ConstraintValidator<ValidPhone, String> {

    @Override
    public boolean isValid(String phone, ConstraintValidatorContext context) {
        if (phone == null || phone.isBlank()) return true;

        if (!phone.matches("\\d{9}")) return false;

        if (!phone.startsWith("9")) return false;

        boolean allSame = phone.chars().distinct().count() == 1;
        if (allSame) return false;

        return true;
    }
}