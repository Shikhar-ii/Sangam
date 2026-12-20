package com.sangam.plans;

import jakarta.validation.constraints.*;
import java.time.Instant;
import java.util.UUID;

public final class PlanDtos {
    private PlanDtos() {}

    public record CreatePlan(
        @NotBlank @Size(min = 3, max = 120) String title,
        @Size(max = 4000) String description,
        @NotBlank String categorySlug,
        @NotBlank String destination,
        @DecimalMin("-90") @DecimalMax("90") double approxLat,
        @DecimalMin("-180") @DecimalMax("180") double approxLng,
        @NotNull Instant startsAt, Instant endsAt,
        @NotBlank String timeZone,
        @PositiveOrZero Integer budgetMin, @PositiveOrZero Integer budgetMax,
        @Pattern(regexp = "[A-Z]{3}") String currency,
        @Min(2) @Max(50) int maxGroupSize,
        boolean requiresApproval) {}

    public record JoinRequestBody(@Size(max = 500) String message) {}

    public record PlanView(UUID id, String title, String description, String categorySlug, String destination,
                           double approxLat, double approxLng, Instant startsAt, String timeZone,
                           Integer budgetMin, Integer budgetMax, String currency, int maxGroupSize, PlanStatus status) {
        static PlanView of(Plan p) {
            return new PlanView(p.getId(), p.getTitle(), p.getDescription(), p.getCategorySlug(), p.getDestination(),
                round(p.getApproxLat()), round(p.getApproxLng()), p.getStartsAt(), p.getTimeZone(),
                p.getBudgetMin(), p.getBudgetMax(), p.getCurrency(), p.getMaxGroupSize(), p.getStatus());
        }
        /** ~1km precision: public views never carry an exact meeting point. */
        private static double round(double v) { return Math.round(v * 100.0) / 100.0; }
    }
}
