package com.praveen.community.directory.service;

import com.praveen.community.directory.dto.ServiceProviderRequest;
import com.praveen.community.directory.entity.ServiceProvider;
import com.praveen.community.directory.repository.ServiceProviderRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.tenant.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServiceDirectoryService {
    private final ServiceProviderRepository providers;

    @Transactional
    public ServiceProvider submit(UUID owner, ServiceProviderRequest request) {
        ServiceProvider p = new ServiceProvider();
        p.setTenantId(TenantContext.requireTenantId());
        p.setOwnerId(owner);
        p.setName(request.getName());
        p.setCategory(request.getCategory());
        p.setContact(request.getContact());
        p.setApproved(false);
        p.setCreatedAt(Instant.now());
        return providers.save(p);
    }

    @Transactional
    public ServiceProvider update(UUID actor, UUID id, ServiceProviderRequest request, boolean isAdmin) {
        ServiceProvider p = providers.findById(id)
                .filter(x -> TenantContext.requireTenantId().equals(x.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("Service provider not found"));
        if (!isAdmin && !actor.equals(p.getOwnerId())) {
            throw new SecurityException("You can only edit your own service provider entry");
        }
        p.setName(request.getName());
        p.setCategory(request.getCategory());
        p.setContact(request.getContact());
        return providers.save(p);
    }

    @Transactional
    public ServiceProvider approve(UUID id) {
        ServiceProvider p = providers.findById(id)
                .filter(x -> TenantContext.requireTenantId().equals(x.getTenantId()))
                .orElseThrow(() -> new IllegalArgumentException("Service provider not found"));
        p.setApproved(true);
        return providers.save(p);
    }

    public List<ServiceProvider> search(String category) {
        UUID t = TenantContext.requireTenantId();
        return category == null || category.trim().isEmpty()
                ? providers.findByTenantIdAndApprovedTrueOrderByRatingDesc(t)
                : providers.findByTenantIdAndCategoryIgnoreCaseAndApprovedTrueOrderByRatingDesc(t, category);
    }

    public List<ServiceProvider> myServices(UUID owner) {
        return providers.findByTenantIdAndOwnerIdOrderByNameAsc(TenantContext.requireTenantId(), owner);
    }

    public List<ServiceProvider> pendingServices() {
        return providers.findByTenantIdAndApprovedFalseOrderByCreatedAtDesc(TenantContext.requireTenantId());
    }
}
