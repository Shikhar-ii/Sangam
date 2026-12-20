# Matching
Deterministic weighted score, 0-100, implemented in `MatchingEngine` (pure Java, unit-tested).
| Factor | Weight | Signal |
|---|---:|---|
| Shared interests | 30% | Jaccard overlap |
| Availability | 25% | overlapping minutes / smaller total window |
| Location | 20% | haversine distance vs smaller discovery radius |
| Budget | 15% | range overlap |
| Group size | 10% | preferred-range overlap |
Missing data scores a neutral 0.5. Weights are configurable (`sangam.matching.weights`, defaults wired in `Weights.defaults()`; binding config to the engine bean is not done yet). Each match returns human-readable reasons. No protected or sensitive attributes are used. The score is not a prediction of friendship or safety. Blocked/ineligible filtering belongs in the candidate query (not yet implemented).
