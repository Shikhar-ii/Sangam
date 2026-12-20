package com.sangam.plans;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface PlanRepository extends JpaRepository<Plan, UUID> {

    /** Row lock so that concurrent approvals/joins serialize on the plan. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Plan p where p.id = :id")
    Optional<Plan> findByIdForUpdate(@Param("id") UUID id);

    /** PostGIS radius search. Excludes plans organised by users blocked in either direction. */
    @Query(value = """
        SELECT p.* FROM plans p
        WHERE p.status IN ('PUBLISHED','FULL') AND p.visibility = 'PUBLIC' AND p.starts_at > now()
          AND ST_DWithin(p.geo, ST_SetSRID(ST_MakePoint(:lng,:lat),4326)::geography, :radiusMeters)
          AND NOT EXISTS (SELECT 1 FROM blocks b WHERE (b.blocker_id = :me AND b.blocked_id = p.organizer_id)
                                                   OR (b.blocker_id = p.organizer_id AND b.blocked_id = :me))
        ORDER BY p.starts_at ASC
        LIMIT :lim OFFSET :off
        """, nativeQuery = true)
    List<Plan> findNearby(@Param("me") UUID me, @Param("lat") double lat, @Param("lng") double lng,
                          @Param("radiusMeters") double radiusMeters, @Param("lim") int limit, @Param("off") int offset);
}
