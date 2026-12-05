package ua.ntu.autosalon.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static ua.ntu.autosalon.model.RequestStatus.*;

class RequestStatusTest {
    @Test
    void allowedTransitions() {
        assertTrue(NEW.canTransitionTo(IN_PROGRESS));
        assertTrue(NEW.canTransitionTo(CANCELLED));
        assertTrue(IN_PROGRESS.canTransitionTo(APPROVED));
        assertTrue(IN_PROGRESS.canTransitionTo(REJECTED));
        assertTrue(APPROVED.canTransitionTo(COMPLETED));
        assertTrue(APPROVED.canTransitionTo(CANCELLED));
    }

    @Test
    void forbiddenTransitions() {
        assertFalse(NEW.canTransitionTo(APPROVED));
        assertFalse(NEW.canTransitionTo(COMPLETED));
        assertFalse(APPROVED.canTransitionTo(REJECTED));
        assertFalse(IN_PROGRESS.canTransitionTo(NEW));
    }

    @Test
    void closedStatusesHaveNoTransitions() {
        for (RequestStatus closed : new RequestStatus[]{REJECTED, CANCELLED, COMPLETED}) {
            assertTrue(closed.isClosed());
            for (RequestStatus target : RequestStatus.values()) {
                assertFalse(closed.canTransitionTo(target), closed + " -> " + target);
            }
        }
    }
}
