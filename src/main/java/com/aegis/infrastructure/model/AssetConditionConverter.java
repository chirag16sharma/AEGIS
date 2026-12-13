package com.aegis.infrastructure.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AssetConditionConverter implements AttributeConverter<AssetCondition, String> {
    @Override public String convertToDatabaseColumn(AssetCondition value) {
        return value == null ? null : value.name().toLowerCase(java.util.Locale.ROOT);
    }
    @Override public AssetCondition convertToEntityAttribute(String value) {
        return value == null ? null : AssetCondition.valueOf(value.toUpperCase(java.util.Locale.ROOT));
    }
}
