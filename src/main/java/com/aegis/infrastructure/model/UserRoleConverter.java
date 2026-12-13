package com.aegis.infrastructure.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class UserRoleConverter implements AttributeConverter<UserRole, String> {
    @Override public String convertToDatabaseColumn(UserRole role) {
        return role == null ? null : role.name().toLowerCase(java.util.Locale.ROOT);
    }
    @Override public UserRole convertToEntityAttribute(String value) {
        return value == null ? null : UserRole.valueOf(value.toUpperCase(java.util.Locale.ROOT));
    }
}
