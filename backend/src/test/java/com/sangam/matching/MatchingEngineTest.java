package com.sangam.matching;

import static org.junit.jupiter.api.Assertions.*;

import com.sangam.matching.MatchingEngine.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MatchingEngineTest {
    private final MatchingEngine engine = new MatchingEngine(Weights.defaults());
    private static Slot sat(int from, int to) { return new Slot(DayOfWeek.SATURDAY, LocalTime.of(from, 0), LocalTime.of(to, 0)); }

    @Test void identicalProfilesScore100() {
        Candidate c = new Candidate(Set.of("hiking"), List.of(sat(9, 17)), 36.5, -117.1, 50.0, 100, 200, 2, 4);
        assertEquals(100, engine.score(c, c).score());
    }

    @Test void disjointProfilesScoreLow() {
        Candidate a = new Candidate(Set.of("hiking"), List.of(sat(9, 12)), 36.5, -117.1, 25.0, 100, 200, 2, 3);
        Candidate b = new Candidate(Set.of("gaming"), List.of(sat(15, 18)), 41.9, 12.5, 25.0, 500, 900, 8, 10);
        assertEquals(0, engine.score(a, b).score());
    }

    @Test void missingPreferencesAreNeutralNotPunishing() {
        Candidate empty = new Candidate(Set.of(), List.of(), null, null, null, null, null, null, null);
        assertEquals(50, engine.score(empty, empty).score());
    }

    @Test void scoreIsAlwaysInRangeAndExplained() {
        Candidate a = new Candidate(Set.of("hiking", "camping"), List.of(sat(9, 17)), 36.5, -117.1, 100.0, 100, 200, 2, 4);
        Candidate b = new Candidate(Set.of("hiking"), List.of(sat(10, 14)), 36.6, -117.0, 100.0, 150, 300, 3, 5);
        Result r = engine.score(a, b);
        assertTrue(r.score() >= 0 && r.score() <= 100);
        assertTrue(r.reasons().contains("You both enjoy hiking."));
    }

    @Test void weightsAreConfigurable() {
        MatchingEngine interestsOnly = new MatchingEngine(new Weights(1, 0, 0, 0, 0));
        Candidate a = new Candidate(Set.of("music"), List.of(), null, null, null, null, null, null, null);
        assertEquals(100, interestsOnly.score(a, a).score());
    }
}
