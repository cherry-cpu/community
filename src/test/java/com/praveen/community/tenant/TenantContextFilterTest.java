package com.praveen.community.tenant;

import com.praveen.community.community.entity.Community;
import com.praveen.community.community.repository.CommunityRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

class TenantContextFilterTest {
    private final TenantContextFilter filter = new TenantContextFilter();

    @AfterEach
    void clearTenantContext() {
        TenantContext.clear();
    }

    @Test
    void doFilterInternal_continuesWithTenant_whenHeaderIsValid() throws Exception {
        UUID tenantId = UUID.randomUUID();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(TenantContextFilter.TENANT_HEADER, tenantId.toString());
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertFalse(chain.getRequest() == null);
        assertNull(TenantContextValue.read());
    }

    @Test
    void doFilterInternal_rejectsRequest_whenHeaderIsMissing() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(new MockHttpServletRequest(), response, new MockFilterChain());

        assertEquals(400, response.getStatus());
    }

    @Test
    void doFilterInternal_skipsOptionsPreflight_whenHeaderIsMissing() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("OPTIONS", "/api/bulk-purchases");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertFalse(chain.getRequest() == null);
    }

    @Test
    void doFilterInternal_resolvesCommunityNameHeader() throws Exception {
        UUID tenantId = UUID.randomUUID();
        Community community = new Community();
        community.setId(tenantId);
        community.setName("Greenwood Villas");
        community.setCode("greenwood");
        community.setActive(true);

        CommunityRepository repo = Mockito.mock(CommunityRepository.class);
        Mockito.when(repo.findByCodeIgnoreCaseAndActiveTrue("Greenwood Villas")).thenReturn(Optional.empty());
        Mockito.when(repo.findByNameIgnoreCaseAndActiveTrue("Greenwood Villas")).thenReturn(Optional.of(community));

        TenantContextFilter repoFilter = new TenantContextFilter(repo);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/bulk-purchases");
        request.addHeader(TenantContextFilter.TENANT_HEADER, "Greenwood Villas");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        repoFilter.doFilter(request, response, chain);

        assertEquals(200, response.getStatus());
        assertFalse(chain.getRequest() == null);
    }

    private static final class TenantContextValue {
        private static UUID read() {
            try {
                return TenantContext.requireTenantId();
            } catch (IllegalStateException ex) {
                return null;
            }
        }
    }
}
