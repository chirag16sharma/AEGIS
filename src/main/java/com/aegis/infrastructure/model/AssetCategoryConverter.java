package com.aegis.infrastructure.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class AssetCategoryConverter implements AttributeConverter<AssetCategory, String> {
    @Override public String convertToDatabaseColumn(AssetCategory value) {
        return value == null ? null : value.name().toLowerCase(java.util.Locale.ROOT);
    }
    @Override public AssetCategory convertToEntityAttribute(String value) {
        return value == null ? null : AssetCategory.valueOf(value.toUpperCase(java.util.Locale.ROOT));
    }
}
