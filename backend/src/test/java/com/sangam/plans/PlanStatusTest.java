package com.sangam.plans;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PlanStatusTest {
    @Test void draftCanPublishButNotComplete() {
        assertTrue(PlanStatus.DRAFT.canTransitionTo(PlanStatus.PUBLISHED));
        assertFalse(PlanStatus.DRAFT.canTransitionTo(PlanStatus.COMPLETED));
    }
    @Test void terminalStatesAreFinal() {
        for (PlanStatus s : new PlanStatus[]{PlanStatus.COMPLETED, PlanStatus.CANCELLED, PlanStatus.EXPIRED})
            for (PlanStatus n : PlanStatus.values()) assertFalse(s.canTransitionTo(n), s + "->" + n);
    }
    @Test void fullPlanReopensWhenSeatFreed() { assertTrue(PlanStatus.FULL.canTransitionTo(PlanStatus.PUBLISHED)); }
}
