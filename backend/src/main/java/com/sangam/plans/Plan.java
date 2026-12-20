package com.sangam.plans;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "plans")
public class Plan {
    @Id @GeneratedValue(strategy = GenerationType.UUID) private UUID id;
    @Column(name = "organizer_id", nullable = false, updatable = false) private UUID organizerId;
    private String title;
    private String description;
    @Column(name = "category_slug") private String categorySlug;
    private String destination;
    @Column(name = "approx_lat") private double approxLat;
    @Column(name = "approx_lng") private double approxLng;
    @Column(name = "starts_at") private Instant startsAt;
    @Column(name = "ends_at") private Instant endsAt;
    @Column(name = "time_zone") private String timeZone;
    @Column(name = "budget_min") private Integer budgetMin;
    @Column(name = "budget_max") private Integer budgetMax;
    private String currency = "USD";
    @Column(name = "max_group_size") private int maxGroupSize;
    @Enumerated(EnumType.STRING) private PlanStatus status = PlanStatus.DRAFT;
    private String visibility = "PUBLIC";
    @Column(name = "requires_approval") private boolean requiresApproval = true;
    @Version private long version;
    @Column(name = "created_at", insertable = false, updatable = false) private Instant createdAt;

    protected Plan() {}
    public Plan(UUID organizerId, String title, String description, String categorySlug, String destination,
                double lat, double lng, Instant startsAt, Instant endsAt, String timeZone,
                Integer budgetMin, Integer budgetMax, String currency, int maxGroupSize, boolean requiresApproval) {
        this.organizerId = organizerId; this.title = title; this.description = description; this.categorySlug = categorySlug;
        this.destination = destination; this.approxLat = lat; this.approxLng = lng; this.startsAt = startsAt; this.endsAt = endsAt;
        this.timeZone = timeZone; this.budgetMin = budgetMin; this.budgetMax = budgetMax;
        if (currency != null) this.currency = currency;
        this.maxGroupSize = maxGroupSize; this.requiresApproval = requiresApproval;
    }

    public void transitionTo(PlanStatus next) {
        if (!status.canTransitionTo(next)) throw new IllegalStateException(status + " -> " + next + " is not allowed");
        this.status = next;
    }

    public UUID getId() { return id; } public UUID getOrganizerId() { return organizerId; }
    public String getTitle() { return title; } public String getDescription() { return description; }
    public String getCategorySlug() { return categorySlug; } public String getDestination() { return destination; }
    public double getApproxLat() { return approxLat; } public double getApproxLng() { return approxLng; }
    public Instant getStartsAt() { return startsAt; } public Instant getEndsAt() { return endsAt; } public String getTimeZone() { return timeZone; }
    public Integer getBudgetMin() { return budgetMin; } public Integer getBudgetMax() { return budgetMax; } public String getCurrency() { return currency; }
    public int getMaxGroupSize() { return maxGroupSize; } public PlanStatus getStatus() { return status; }
    public String getVisibility() { return visibility; } public boolean isRequiresApproval() { return requiresApproval; }
}
