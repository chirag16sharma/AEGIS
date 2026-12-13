package com.aegis.infrastructure.service;

import java.util.Map;

import org.springframework.stereotype.Component;

import com.aegis.infrastructure.exception.InvalidStatusTransitionException;
import com.aegis.infrastructure.model.ReportStatus;

/** Explicit linear state machine for report lifecycle. */
@Component
public class ReportStatusStateMachine {
    private static final Map<ReportStatus, ReportStatus> NEXT = Map.of(
            ReportStatus.REPORTED, ReportStatus.UNDER_REVIEW,
            ReportStatus.UNDER_REVIEW, ReportStatus.ASSIGNED,
            ReportStatus.ASSIGNED, ReportStatus.IN_PROGRESS,
            ReportStatus.IN_PROGRESS, ReportStatus.COMPLETED,
            ReportStatus.COMPLETED, ReportStatus.VERIFIED);

    public ReportStatus next(ReportStatus current) {
        return NEXT.get(current);
    }

    public void requireNext(ReportStatus current, ReportStatus requested) {
        ReportStatus expected = next(current);
        if (requested != expected) {
            String expectedText = expected == null ? "no further status" : expected.label();
            throw new InvalidStatusTransitionException("Cannot transition report from " + current.label()
                    + " to " + requested.label() + ". Next allowed status: " + expectedText + ".");
        }
    }
}
