package com.sangam.plans;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import static com.sangam.plans.PlanStatus.*;

public enum PlanStatus {
    DRAFT, PUBLISHED, FULL, IN_PROGRESS, COMPLETED, CANCELLED, EXPIRED;

    private static final Map<PlanStatus, Set<PlanStatus>> ALLOWED = Map.of(
        DRAFT, EnumSet.of(PUBLISHED, CANCELLED),
        PUBLISHED, EnumSet.of(FULL, IN_PROGRESS, CANCELLED, EXPIRED),
        FULL, EnumSet.of(PUBLISHED, IN_PROGRESS, CANCELLED),
        IN_PROGRESS, EnumSet.of(COMPLETED, CANCELLED),
        COMPLETED, EnumSet.noneOf(PlanStatus.class),
        CANCELLED, EnumSet.noneOf(PlanStatus.class),
        EXPIRED, EnumSet.noneOf(PlanStatus.class));

    public boolean canTransitionTo(PlanStatus next) { return ALLOWED.get(this).contains(next); }
}
