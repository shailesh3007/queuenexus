package io.queuenexus.queue;

import io.queuenexus.identity.StaffDirectory;
import io.queuenexus.identity.StaffPrincipal;
import io.queuenexus.reliability.CommandRecords.Actor;
import io.queuenexus.shared.BusinessProblem;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class QueueAuthority {
    private final StaffDirectory staff;

    QueueAuthority(StaffDirectory staff) {
        this.staff = staff;
    }

    Actor reception(UUID establishment, StaffPrincipal principal) {
        StaffPrincipal current = current(establishment, principal);
        if (!role(current, "RECEPTIONIST")) {
            throw BusinessProblem.forbidden();
        }
        return new Actor(establishment, current.id(), "STAFF", "RECEPTIONIST");
    }

    Actor supervisor(UUID establishment, StaffPrincipal principal) {
        StaffPrincipal current = current(establishment, principal);
        if (!role(current, "SUPERVISOR")) {
            throw BusinessProblem.forbidden();
        }
        return new Actor(establishment, current.id(), "STAFF", "SUPERVISOR");
    }

    Actor counter(UUID establishment, StaffPrincipal principal, UUID counter, boolean operatorRequired) {
        StaffPrincipal current = current(establishment, principal);
        boolean operator = role(current, "COUNTER_OPERATOR");
        if ((!operator && (operatorRequired || !role(current, "RECEPTIONIST")))
                || !staff.mayOperateCounter(current, counter)) {
            throw BusinessProblem.forbidden();
        }
        return new Actor(establishment, current.id(), "STAFF", operator ? "COUNTER_OPERATOR" : "RECEPTIONIST");
    }

    Actor counterMode(UUID establishment, StaffPrincipal principal, UUID counter, boolean supervisorRequired) {
        StaffPrincipal current = current(establishment, principal);
        if (role(current, "SUPERVISOR")) {
            return new Actor(establishment, current.id(), "STAFF", "SUPERVISOR");
        }
        if (supervisorRequired || !role(current, "COUNTER_OPERATOR") || !staff.mayOperateCounter(current, counter)) {
            throw BusinessProblem.forbidden();
        }
        return new Actor(establishment, current.id(), "STAFF", "COUNTER_OPERATOR");
    }

    private StaffPrincipal current(UUID establishment, StaffPrincipal principal) {
        if (principal == null || !establishment.equals(principal.establishmentId())) {
            throw BusinessProblem.forbidden();
        }
        return staff.current(establishment, principal.id()).filter(principal::hasSameAuthority).orElseThrow(BusinessProblem::forbidden);
    }

    private static boolean role(StaffPrincipal principal, String role) {
        return principal.getAuthorities().stream().anyMatch(grant -> grant.getAuthority().equals("ROLE_" + role));
    }
}
