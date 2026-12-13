package com.aegis.infrastructure.validation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

@Documented
@Constraint(validatedBy = ReportPhotoValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidReportPhoto {
    String message() default "Photo must be a JPEG, PNG, or WebP image up to 5 MiB with a matching extension";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
