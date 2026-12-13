package com.aegis.infrastructure.model;

public enum WorkOrderPriority {
    LOW("low"), MEDIUM("medium"), HIGH("high"), CRITICAL("critical");

    private final String databaseValue;
    WorkOrderPriority(String databaseValue) { this.databaseValue = databaseValue; }
    public String databaseValue() { return databaseValue; }
    public static WorkOrderPriority fromDatabase(String value) {
        for (var priority : values()) if (priority.databaseValue.equals(value)) return priority;
        throw new IllegalArgumentException("Unknown work order priority");
    }
}
