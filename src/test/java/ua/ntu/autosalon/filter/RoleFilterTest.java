package ua.ntu.autosalon.filter;

import org.junit.jupiter.api.Test;
import ua.ntu.autosalon.model.Role;

import static org.junit.jupiter.api.Assertions.*;

class RoleFilterTest {
    @Test
    void adminAreaIsForAdminsOnly() {
        assertTrue(RoleFilter.isAllowed("/admin/users", Role.ADMIN));
        assertFalse(RoleFilter.isAllowed("/admin/users", Role.MANAGER));
        assertFalse(RoleFilter.isAllowed("/admin/users", Role.CLIENT));
    }

    @Test
    void managerAreaIsForStaff() {
        assertTrue(RoleFilter.isAllowed("/manager/requests", Role.MANAGER));
        assertTrue(RoleFilter.isAllowed("/manager/requests", Role.ADMIN));
        assertFalse(RoleFilter.isAllowed("/manager/requests", Role.CLIENT));
    }

    @Test
    void clientAreaIsForClientsOnly() {
        assertTrue(RoleFilter.isAllowed("/client/requests", Role.CLIENT));
        assertFalse(RoleFilter.isAllowed("/client/requests", Role.MANAGER));
        assertFalse(RoleFilter.isAllowed("/client/requests", Role.ADMIN));
    }

    @Test
    void otherAuthenticatedPagesAreOpenToEveryRole() {
        for (Role r : Role.values()) {
            assertTrue(RoleFilter.isAllowed("/profile", r));
        }
    }
}
