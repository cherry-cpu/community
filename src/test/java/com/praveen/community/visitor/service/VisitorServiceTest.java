package com.praveen.community.visitor.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.repository.AuditLogRepository;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.visitor.dto.VisitorRequest;
import com.praveen.community.visitor.dto.VisitorResponse;
import com.praveen.community.visitor.entity.VisitorPass;
import com.praveen.community.visitor.entity.VisitorStatus;
import com.praveen.community.visitor.repository.ParcelRepository;
import com.praveen.community.visitor.repository.ParcelStatusEventRepository;
import com.praveen.community.visitor.repository.VisitorPassRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisitorServiceTest {
    @Mock
    VisitorPassRepository visitors;
    @Mock
    ParcelRepository parcels;
    @Mock
    ParcelStatusEventRepository parcelEvents;
    @Mock
    AuditLogRepository audits;
    @Mock
    UserAccountRepository users;
    @Mock
    VillaRepository villas;
    @Mock
    NotificationRepository notifications;

    @AfterEach
    void clear() {
        TenantContext.clear();
    }

    @Test
    void createVisitorPass_notifiesVillaOwner_andRequiresOwnerConfirmationBeforeScan() {
        UUID tenantId = UUID.randomUUID();
        UUID villaId = UUID.randomUUID();
        UUID ownerId = UUID.randomUUID();
        UUID securityId = UUID.randomUUID();
        TenantContext.setTenantId(tenantId);

        Villa villa = new Villa();
        villa.setId(villaId);
        villa.setTenantId(tenantId);
        villa.setVillaNumber("A-101");

        UserAccount owner = new UserAccount();
        owner.setId(ownerId);
        owner.setTenantId(tenantId);
        owner.setFullName("John Owner");
        owner.setVillaId(villaId);

        when(villas.findByTenantIdAndVillaNumberIgnoreCase(tenantId, "A-101")).thenReturn(Optional.of(villa));
        when(villas.findByTenantIdOrderByVillaNumberAsc(tenantId)).thenReturn(List.of(villa));
        when(users.findByTenantIdAndVillaIdOrderByFullNameAsc(tenantId, villaId)).thenReturn(List.of(owner));
        when(users.findById(ownerId)).thenReturn(Optional.of(owner));
        when(users.findByTenantIdOrderByFullNameAsc(tenantId)).thenReturn(List.of(owner));
        when(visitors.save(any())).thenAnswer(i -> {
            VisitorPass p = i.getArgument(0);
            if (p.getId() == null) p.setId(UUID.randomUUID());
            return p;
        });

        VisitorRequest req = new VisitorRequest();
        req.setVisitorName("Alice Guest");
        req.setVillaNumber("A-101");
        req.setApartmentDetails("Ground Floor");
        req.setValidFrom(Instant.now().minusSeconds(60));
        req.setValidUntil(Instant.now().plusSeconds(3600));

        VisitorService service = new VisitorService(visitors, parcels, parcelEvents, audits, users, villas, notifications);
        VisitorResponse created = service.create(UUID.randomUUID(), req);

        assertEquals(VisitorStatus.PENDING, created.getStatus());
        assertEquals("A-101", created.getVillaNumber());
        assertEquals("Ground Floor", created.getApartmentDetails());

        ArgumentCaptor<Notification> notifCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notifications).save(notifCaptor.capture());
        assertEquals(ownerId, notifCaptor.getValue().getUserId());
        assertEquals("Visitor approval required", notifCaptor.getValue().getTitle());

        VisitorPass storedPass = new VisitorPass();
        storedPass.setId(created.getId());
        storedPass.setTenantId(tenantId);
        storedPass.setResidentId(ownerId);
        storedPass.setVisitorName("Alice Guest");
        storedPass.setVillaNumber("A-101");
        storedPass.setQrToken(created.getQrToken());
        storedPass.setStatus(VisitorStatus.PENDING);
        storedPass.setValidFrom(req.getValidFrom());
        storedPass.setValidUntil(req.getValidUntil());

        when(visitors.findByQrToken(created.getQrToken())).thenReturn(Optional.of(storedPass));
        assertThrows(IllegalArgumentException.class, () -> service.scan(securityId, created.getQrToken()));

        when(visitors.findById(created.getId())).thenReturn(Optional.of(storedPass));
        VisitorResponse confirmed = service.approve(ownerId, created.getId());
        assertEquals(VisitorStatus.APPROVED, confirmed.getStatus());

        VisitorResponse scanned = service.scan(securityId, created.getQrToken());
        assertEquals(VisitorStatus.USED, scanned.getStatus());
    }
}
