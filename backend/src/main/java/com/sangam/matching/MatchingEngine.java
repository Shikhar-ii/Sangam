package com.sangam.matching;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;

/**
 * Deterministic, explainable weighted scoring (0-100). Pure and framework-free so it is trivially testable.
 * Uses no protected or sensitive attributes. Missing data scores neutral (0.5), never negative.
 */
public class MatchingEngine {

    public record Weights(double interests, double availability, double location, double budget, double groupSize) {
        public static Weights defaults() { return new Weights(0.30, 0.25, 0.20, 0.15, 0.10); }
        double sum() { return interests + availability + location + budget + groupSize; }
    }
    public record Slot(DayOfWeek day, LocalTime start, LocalTime end) {}
    public record Candidate(Set<String> interests, List<Slot> availability, Double lat, Double lng, Double radiusKm,
                            Integer budgetMin, Integer budgetMax, Integer groupMin, Integer groupMax) {}
    public record Result(int score, List<String> reasons) {}

    private static final double NEUTRAL = 0.5;
    private final Weights w;

    public MatchingEngine(Weights weights) {
        if (weights.sum() <= 0) throw new IllegalArgumentException("weights must sum to a positive number");
        this.w = weights;
    }

    public Result score(Candidate a, Candidate b) {
        List<String> reasons = new ArrayList<>();
        double total = 0;

        // interests: Jaccard overlap
        double si = NEUTRAL;
        if (!a.interests().isEmpty() && !b.interests().isEmpty()) {
            Set<String> shared = new TreeSet<>(a.interests()); shared.retainAll(b.interests());
            Set<String> union = new HashSet<>(a.interests()); union.addAll(b.interests());
            si = (double) shared.size() / union.size();
            shared.stream().limit(2).forEach(s -> reasons.add("You both enjoy " + s.toLowerCase(Locale.ROOT) + "."));
        }
        total += w.interests() * si;

        // availability: overlapping minutes relative to the smaller total window
        double sa = NEUTRAL;
        if (!a.availability().isEmpty() && !b.availability().isEmpty()) {
            long overlap = 0;
            for (Slot x : a.availability()) for (Slot y : b.availability()) overlap += overlapMinutes(x, y);
            long base = Math.min(totalMinutes(a.availability()), totalMinutes(b.availability()));
            sa = base == 0 ? 0 : Math.min(1.0, (double) overlap / base);
            if (overlap > 0) reasons.add("Your availability overlaps.");
        }
        total += w.availability() * sa;

        // location: haversine distance vs. the smaller discovery radius
        double sl = NEUTRAL;
        if (a.lat() != null && a.lng() != null && b.lat() != null && b.lng() != null) {
            double d = haversineKm(a.lat(), a.lng(), b.lat(), b.lng());
            double radius = Math.min(Optional.ofNullable(a.radiusKm()).orElse(25.0), Optional.ofNullable(b.radiusKm()).orElse(25.0));
            sl = d > radius ? 0 : 1 - (d / radius) * 0.5;
            if (d <= radius) reasons.add("You are in the same area or destination.");
        }
        total += w.location() * sl;

        // budget: range overlap
        double sb = NEUTRAL;
        if (a.budgetMin() != null && a.budgetMax() != null && b.budgetMin() != null && b.budgetMax() != null) {
            int lo = Math.max(a.budgetMin(), b.budgetMin()), hi = Math.min(a.budgetMax(), b.budgetMax());
            sb = hi >= lo ? 1.0 : 0.0;
            if (hi >= lo) reasons.add("Your activity budgets overlap.");
        }
        total += w.budget() * sb;

        // group size: preferred range overlap
        double sg = NEUTRAL;
        if (a.groupMin() != null && a.groupMax() != null && b.groupMin() != null && b.groupMax() != null) {
            sg = Math.max(a.groupMin(), b.groupMin()) <= Math.min(a.groupMax(), b.groupMax()) ? 1.0 : 0.0;
            if (sg == 1.0) reasons.add("You prefer similar group sizes.");
        }
        total += w.groupSize() * sg;

        int score = (int) Math.round(100.0 * total / w.sum());
        return new Result(Math.max(0, Math.min(100, score)), List.copyOf(reasons));
    }

    private static long overlapMinutes(Slot x, Slot y) {
        if (x.day() != y.day()) return 0;
        LocalTime s = x.start().isAfter(y.start()) ? x.start() : y.start();
        LocalTime e = x.end().isBefore(y.end()) ? x.end() : y.end();
        return e.isAfter(s) ? java.time.Duration.between(s, e).toMinutes() : 0;
    }
    private static long totalMinutes(List<Slot> slots) {
        return slots.stream().mapToLong(s -> java.time.Duration.between(s.start(), s.end()).toMinutes()).sum();
    }
    static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double r = 6371.0088, dLat = Math.toRadians(lat2 - lat1), dLon = Math.toRadians(lon2 - lon1);
        double h = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * r * Math.asin(Math.sqrt(h));
    }
}
