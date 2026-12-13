package com.aegis.infrastructure.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ReportStatusConverter implements AttributeConverter<ReportStatus, String> {
    @Override public String convertToDatabaseColumn(ReportStatus status) {
        return status == null ? null : status.databaseValue();
    }
    @Override public ReportStatus convertToEntityAttribute(String value) {
        return value == null ? null : ReportStatus.fromDatabase(value);
    }
}
