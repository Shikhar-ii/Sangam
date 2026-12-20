package com.sangam.plans;

import com.sangam.users.CurrentUser;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/plans")
public class PlanController {
    private final PlanService service;
    private final CurrentUser me;
    public PlanController(PlanService service, CurrentUser me) { this.service = service; this.me = me; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    PlanDtos.PlanView create(@Valid @RequestBody PlanDtos.CreatePlan body, Authentication auth) {
        return PlanDtos.PlanView.of(service.createDraft(me.id(auth), body));
    }

    @PostMapping("/{id}/publish")
    PlanDtos.PlanView publish(@PathVariable UUID id, Authentication auth) { return PlanDtos.PlanView.of(service.publish(me.id(auth), id)); }

    @PostMapping("/{id}/cancel")
    PlanDtos.PlanView cancel(@PathVariable UUID id, Authentication auth) { return PlanDtos.PlanView.of(service.cancel(me.id(auth), id)); }

    @PostMapping("/{id}/join-requests") @ResponseStatus(HttpStatus.ACCEPTED)
    void join(@PathVariable UUID id, @Valid @RequestBody(required = false) PlanDtos.JoinRequestBody body, Authentication auth) {
        service.requestToJoin(me.id(auth), id, body == null ? null : body.message());
    }

    @PostMapping("/{id}/join-requests/{requestId}/approve") @ResponseStatus(HttpStatus.NO_CONTENT)
    void approve(@PathVariable UUID id, @PathVariable UUID requestId, Authentication auth) { service.decide(me.id(auth), id, requestId, true); }

    @PostMapping("/{id}/join-requests/{requestId}/decline") @ResponseStatus(HttpStatus.NO_CONTENT)
    void decline(@PathVariable UUID id, @PathVariable UUID requestId, Authentication auth) { service.decide(me.id(auth), id, requestId, false); }

    @PostMapping("/{id}/leave") @ResponseStatus(HttpStatus.NO_CONTENT)
    void leave(@PathVariable UUID id, Authentication auth) { service.leave(me.id(auth), id); }

    @GetMapping("/nearby")
    List<PlanDtos.PlanView> nearby(@RequestParam double lat, @RequestParam double lng,
                                   @RequestParam(defaultValue = "25") double radiusKm,
                                   @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size,
                                   Authentication auth) {
        return service.nearby(me.id(auth), lat, lng, Math.min(radiusKm, 500), page, size).stream().map(PlanDtos.PlanView::of).toList();
    }
}
