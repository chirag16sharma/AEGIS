package com.aegis.infrastructure.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class WorkOrderPriorityConverter implements AttributeConverter<WorkOrderPriority, String> {
    @Override public String convertToDatabaseColumn(WorkOrderPriority value) {
        return value == null ? null : value.databaseValue();
    }
    @Override public WorkOrderPriority convertToEntityAttribute(String value) {
        return value == null ? null : WorkOrderPriority.fromDatabase(value);
    }
}
