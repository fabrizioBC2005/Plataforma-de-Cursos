package com.plataforma.cursos.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = PhoneValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidPhone {
    String message() default "Teléfono inválido. Debe tener 9 dígitos, comenzar con 9 y no tener todos los números repetidos";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}