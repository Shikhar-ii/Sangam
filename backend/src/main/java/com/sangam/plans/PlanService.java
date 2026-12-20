package com.sangam.plans;

import com.sangam.common.ApiException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PlanService {
    private final PlanRepository plans;
    private final JdbcClient jdbc;
    public PlanService(PlanRepository plans, JdbcClient jdbc) { this.plans = plans; this.jdbc = jdbc; }

    @Transactional
    public Plan createDraft(UUID organizer, PlanDtos.CreatePlan r) {
        if (r.startsAt().isBefore(Instant.now())) throw new ApiException(HttpStatus.BAD_REQUEST, "PLAN_IN_PAST", "Start time must be in the future.");
        Plan p = plans.save(new Plan(organizer, r.title(), r.description(), r.categorySlug(), r.destination(), r.approxLat(), r.approxLng(),
            r.startsAt(), r.endsAt(), r.timeZone(), r.budgetMin(), r.budgetMax(), r.currency(), r.maxGroupSize(), r.requiresApproval()));
        jdbc.sql("INSERT INTO plan_participants (plan_id, user_id, role) VALUES (:p,:u,'ORGANIZER')").param("p", p.getId()).param("u", organizer).update();
        return p;
    }

    @Transactional
    public Plan publish(UUID actor, UUID planId) {
        Plan p = ownedForUpdate(actor, planId);
        transition(p, PlanStatus.PUBLISHED);
        return p;
    }

    @Transactional
    public Plan cancel(UUID actor, UUID planId) {
        Plan p = ownedForUpdate(actor, planId);
        transition(p, PlanStatus.CANCELLED);
        return p;
    }

    /** Creates a join request; auto-approves (and takes a seat) when the plan does not require approval. */
    @Transactional
    public void requestToJoin(UUID user, UUID planId, String message) {
        Plan p = plans.findByIdForUpdate(planId).orElseThrow(this::notFound);
        if (p.getStatus() != PlanStatus.PUBLISHED) throw new ApiException(HttpStatus.CONFLICT, "PLAN_NOT_OPEN", "This plan is not accepting requests.");
        if (isBlockedEitherWay(user, p.getOrganizerId())) throw notFound(); // do not reveal blocks
        if (isParticipant(planId, user)) throw new ApiException(HttpStatus.CONFLICT, "ALREADY_JOINED", "You are already in this plan.");
        int inserted = jdbc.sql("INSERT INTO join_requests (plan_id, user_id, message) VALUES (:p,:u,:m) ON CONFLICT (plan_id, user_id) DO NOTHING")
            .param("p", planId).param("u", user).param("m", message).update();
        if (inserted == 0) throw new ApiException(HttpStatus.CONFLICT, "REQUEST_EXISTS", "You already requested to join.");
        if (!p.isRequiresApproval()) seat(p, user);
    }

    @Transactional
    public void decide(UUID organizer, UUID planId, UUID requestId, boolean approve) {
        Plan p = ownedForUpdate(organizer, planId);
        UUID applicant = jdbc.sql("SELECT user_id FROM join_requests WHERE id=:r AND plan_id=:p AND status='PENDING'")
            .param("r", requestId).param("p", planId).query(UUID.class).optional()
            .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REQUEST_NOT_FOUND", "Join request not found."));
        if (approve) {
            seat(p, applicant);
            jdbc.sql("UPDATE join_requests SET status='APPROVED', decided_at=now() WHERE id=:r").param("r", requestId).update();
        } else {
            jdbc.sql("UPDATE join_requests SET status='DECLINED', decided_at=now() WHERE id=:r").param("r", requestId).update();
        }
    }

    @Transactional
    public void leave(UUID user, UUID planId) {
        Plan p = plans.findByIdForUpdate(planId).orElseThrow(this::notFound);
        if (p.getOrganizerId().equals(user)) throw new ApiException(HttpStatus.CONFLICT, "ORGANIZER_CANNOT_LEAVE", "Cancel the plan instead.");
        int n = jdbc.sql("DELETE FROM plan_participants WHERE plan_id=:p AND user_id=:u").param("p", planId).param("u", user).update();
        if (n > 0 && p.getStatus() == PlanStatus.FULL) p.transitionTo(PlanStatus.PUBLISHED);
    }

    @Transactional(readOnly = true)
    public List<Plan> nearby(UUID me, double lat, double lng, double radiusKm, int page, int size) {
        int s = Math.min(Math.max(size, 1), 50);
        return plans.findNearby(me, lat, lng, radiusKm * 1000, s, Math.max(page, 0) * s);
    }

    // ---- internals (caller holds the plan row lock)
    private void seat(Plan p, UUID user) {
        if (participantCount(p.getId()) >= p.getMaxGroupSize())
            throw new ApiException(HttpStatus.CONFLICT, "PLAN_FULL", "No spots left.");
        jdbc.sql("INSERT INTO plan_participants (plan_id, user_id) VALUES (:p,:u) ON CONFLICT DO NOTHING").param("p", p.getId()).param("u", user).update();
        if (participantCount(p.getId()) >= p.getMaxGroupSize() && p.getStatus() == PlanStatus.PUBLISHED) p.transitionTo(PlanStatus.FULL);
    }

    private Plan ownedForUpdate(UUID actor, UUID planId) {
        Plan p = plans.findByIdForUpdate(planId).orElseThrow(this::notFound);
        if (!p.getOrganizerId().equals(actor)) throw notFound(); // BOLA: do not confirm existence to non-owners
        return p;
    }

    private void transition(Plan p, PlanStatus next) {
        if (!p.getStatus().canTransitionTo(next))
            throw new ApiException(HttpStatus.CONFLICT, "INVALID_TRANSITION", "Cannot move plan from " + p.getStatus() + " to " + next + ".");
        p.transitionTo(next);
    }

    private long participantCount(UUID planId) {
        return jdbc.sql("SELECT count(*) FROM plan_participants WHERE plan_id=:p").param("p", planId).query(Long.class).single();
    }
    private boolean isParticipant(UUID planId, UUID user) {
        return jdbc.sql("SELECT count(*) FROM plan_participants WHERE plan_id=:p AND user_id=:u").param("p", planId).param("u", user).query(Long.class).single() > 0;
    }
    private boolean isBlockedEitherWay(UUID a, UUID b) {
        return jdbc.sql("SELECT count(*) FROM blocks WHERE (blocker_id=:a AND blocked_id=:b) OR (blocker_id=:b AND blocked_id=:a)")
            .param("a", a).param("b", b).query(Long.class).single() > 0;
    }
    private ApiException notFound() { return new ApiException(HttpStatus.NOT_FOUND, "PLAN_NOT_FOUND", "Plan not found."); }
}
