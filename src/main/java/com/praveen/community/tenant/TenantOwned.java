package com.praveen.community.tenant;

import java.util.UUID;

/**
 * Contract for persisted records owned by a community tenant.
 */
public interface TenantOwned {
    UUID getTenantId();

    void setTenantId(UUID tenantId);
}
