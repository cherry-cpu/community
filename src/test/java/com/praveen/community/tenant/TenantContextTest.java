package com.praveen.community.tenant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TenantContextTest {
    @AfterEach
    void clearTenantContext() {
        TenantContext.clear();
    }

    @Test
    void requireTenantId_returnsCurrentTenant_whenTenantWasSet() {
        UUID tenantId = UUID.randomUUID();
        TenantContext.setTenantId(tenantId);

        assertEquals(tenantId, TenantContext.requireTenantId());
    }

    @Test
    void requireTenantId_throwsWhenTenantWasNotSet() {
        assertThrows(IllegalStateException.class, TenantContext::requireTenantId);
    }
}
