package com.aegis.infrastructure.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.aegis.infrastructure.exception.InvalidStatusTransitionException;
import com.aegis.infrastructure.model.ReportStatus;

class ReportStatusStateMachineTest {
    private final ReportStatusStateMachine machine = new ReportStatusStateMachine();

    @Test
    void acceptsEveryAdjacentTransitionInLifecycleOrder() {
        ReportStatus[] states = ReportStatus.values();
        for (int i = 0; i < states.length - 1; i++) {
            assertEquals(states[i + 1], machine.next(states[i]));
            machine.requireNext(states[i], states[i + 1]);
        }
        assertEquals(null, machine.next(ReportStatus.VERIFIED));
    }

    @Test
    void rejectsSkippingBackwardAndRepeatedTransitions() {
        assertThrows(InvalidStatusTransitionException.class,
                () -> machine.requireNext(ReportStatus.REPORTED, ReportStatus.ASSIGNED));
        assertThrows(InvalidStatusTransitionException.class,
                () -> machine.requireNext(ReportStatus.IN_PROGRESS, ReportStatus.UNDER_REVIEW));
        assertThrows(InvalidStatusTransitionException.class,
                () -> machine.requireNext(ReportStatus.COMPLETED, ReportStatus.COMPLETED));
        assertThrows(InvalidStatusTransitionException.class,
                () -> machine.requireNext(ReportStatus.VERIFIED, ReportStatus.REPORTED));
    }
}
