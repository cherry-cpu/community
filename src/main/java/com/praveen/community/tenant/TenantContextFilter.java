package com.praveen.community.tenant;

import com.praveen.community.community.repository.CommunityRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

/**
 * Resolves the tenant header (UUID, short code, or community name) for requests before authentication.
 */
@Component
public class TenantContextFilter extends OncePerRequestFilter {
    public static final String TENANT_HEADER = "X-Tenant-Id";

    private final CommunityRepository communityRepository;

    public TenantContextFilter() {
        this.communityRepository = null;
    }

    @Autowired
    public TenantContextFilter(CommunityRepository communityRepository) {
        this.communityRepository = communityRepository;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (path.equals(contextPath + "/api/communities")
                || path.startsWith(contextPath + "/api/communities/")
                || path.equals(contextPath + "/api/super-admin")
                || path.startsWith(contextPath + "/api/super-admin/")) {
            return true;
        }
        return path.endsWith(".html")
                || path.endsWith(".css")
                || path.endsWith(".js")
                || path.endsWith(".ico")
                || path.equals(contextPath + "/error")
                || path.startsWith(contextPath + "/swagger-ui")
                || path.startsWith(contextPath + "/v3/api-docs")
                || path.startsWith(contextPath + "/actuator")
                || path.startsWith(contextPath + "/h2-console");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String value = request.getHeader(TENANT_HEADER);
        if (value == null || value.trim().isEmpty()) {
            response.sendError(HttpStatus.BAD_REQUEST.value(), "X-Tenant-Id header (community name or ID) is required");
            return;
        }

        Optional<UUID> resolved = resolveTenantId(value.trim());
        if (resolved.isEmpty()) {
            response.sendError(HttpStatus.BAD_REQUEST.value(), "Unknown community or invalid X-Tenant-Id");
            return;
        }

        try {
            TenantContext.setTenantId(resolved.get());
            filterChain.doFilter(request, response);
        } finally {
            TenantContext.clear();
        }
    }

    private Optional<UUID> resolveTenantId(String value) {
        try {
            return Optional.of(UUID.fromString(value));
        } catch (IllegalArgumentException ignored) {
            if (communityRepository == null) {
                return Optional.empty();
            }
            return communityRepository.findByCodeIgnoreCaseAndActiveTrue(value)
                    .or(() -> communityRepository.findByNameIgnoreCaseAndActiveTrue(value))
                    .map(com.praveen.community.community.entity.Community::getId);
        }
    }
}
