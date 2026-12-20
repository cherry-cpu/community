package com.praveen.community.event.service;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.event.dto.EventContributionRequest;
import com.praveen.community.event.dto.EventExpenseRequest;
import com.praveen.community.event.dto.EventImageRequest;
import com.praveen.community.event.dto.EventRequest;
import com.praveen.community.event.dto.EventResponse;
import com.praveen.community.event.dto.EventSettlementResponse;
import com.praveen.community.event.entity.CommunityEvent;
import com.praveen.community.event.entity.EventContribution;
import com.praveen.community.event.entity.EventExpense;
import com.praveen.community.event.entity.EventImage;
import com.praveen.community.event.entity.EventParticipation;
import com.praveen.community.event.entity.EventParticipationType;
import com.praveen.community.event.entity.EventStatus;
import com.praveen.community.event.repository.CommunityEventRepository;
import com.praveen.community.event.repository.EventContributionRepository;
import com.praveen.community.event.repository.EventExpenseRepository;
import com.praveen.community.event.repository.EventImageRepository;
import com.praveen.community.event.repository.EventParticipationRepository;
import com.praveen.community.exception.ResourceNotFoundException;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EventService {
    private final CommunityEventRepository events;
    private final EventContributionRepository contributions;
    private final EventExpenseRepository expenses;
    private final EventParticipationRepository participations;
    private final EventImageRepository images;
    private final UserAccountRepository users;
    private final NotificationRepository notifications;
    private final VillaRepository villas;

    public EventService(CommunityEventRepository events,
                        EventContributionRepository contributions,
                        EventExpenseRepository expenses,
                        EventParticipationRepository participations,
                        EventImageRepository images,
                        UserAccountRepository users,
                        NotificationRepository notifications) {
        this(events, contributions, expenses, participations, images, users, notifications, null);
    }

    @Autowired
    public EventService(CommunityEventRepository events,
                        EventContributionRepository contributions,
                        EventExpenseRepository expenses,
                        EventParticipationRepository participations,
                        EventImageRepository images,
                        UserAccountRepository users,
                        NotificationRepository notifications,
                        VillaRepository villas) {
        this.events = events;
        this.contributions = contributions;
        this.expenses = expenses;
        this.participations = participations;
        this.images = images;
        this.users = users;
        this.notifications = notifications;
        this.villas = villas;
    }

    @Transactional
    public EventResponse create(UUID user, EventRequest r) {
        if (!r.getEndsAt().isAfter(r.getStartsAt())) {
            throw new IllegalArgumentException("Event end must be after start");
        }
        CommunityEvent e = new CommunityEvent();
        e.setTenantId(TenantContext.requireTenantId());
        e.setCreatedBy(user);
        e.setTitle(r.getTitle());
        e.setDescription(r.getDescription());
        e.setStartsAt(r.getStartsAt());
        e.setEndsAt(r.getEndsAt());
        e.setBudget(money(r.getBudget()));
        e.setStatus(EventStatus.PUBLISHED);
        e.setCreatedAt(Instant.now());
        CommunityEvent saved = events.save(e);
        notifyResidents(saved);
        return out(saved);
    }

    public List<EventResponse> list() {
        return events.findByTenantIdOrderByStartsAtAsc(TenantContext.requireTenantId())
                .stream()
                .map(this::out)
                .collect(Collectors.toList());
    }

    public List<EventResponse.ParticipantDetail> participants(UUID eventId) {
        CommunityEvent e = owned(eventId);
        return buildParticipants(e.getTenantId(), e.getId());
    }

    @Transactional
    public EventResponse contribute(UUID user, UUID id, EventContributionRequest r) {
        CommunityEvent e = owned(id);
        EventContribution c = new EventContribution();
        c.setTenantId(e.getTenantId());
        c.setEventId(id);
        c.setResidentId(user);
        c.setAmount(money(r.getAmount()));
        c.setCreatedAt(Instant.now());
        contributions.save(c);
        return out(e);
    }

    @Transactional
    public EventResponse expense(UUID user, UUID id, EventExpenseRequest r) {
        CommunityEvent e = owned(id);
        EventExpense x = new EventExpense();
        x.setTenantId(e.getTenantId());
        x.setEventId(id);
        x.setRecordedBy(user);
        x.setDescription(r.getDescription());
        x.setAmount(money(r.getAmount()));
        x.setCreatedAt(Instant.now());
        expenses.save(x);
        return out(e);
    }

    @Transactional
    public EventResponse participate(UUID user, UUID id, EventParticipationType type) {
        CommunityEvent e = owned(id);
        if (e.getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalArgumentException("Event is not open");
        }
        if (participations.findByTenantIdAndEventIdAndResidentIdAndType(
                TenantContext.requireTenantId(), id, user, type).isPresent()) {
            return out(e);
        }
        EventParticipation p = new EventParticipation();
        p.setTenantId(e.getTenantId());
        p.setEventId(id);
        p.setResidentId(user);
        p.setType(type);
        p.setCreatedAt(Instant.now());
        participations.save(p);
        return out(e);
    }

    @Transactional
    public EventResponse changeStatus(UUID id, EventStatus status) {
        CommunityEvent e = owned(id);
        e.setStatus(status);
        return out(events.save(e));
    }

    @Transactional
    public EventSettlementResponse settle(UUID user, UUID id) {
        CommunityEvent e = owned(id);
        if (e.getStatus() != EventStatus.PUBLISHED && e.getStatus() != EventStatus.COMPLETED) {
            throw new IllegalArgumentException("Event cannot be settled in this state");
        }
        e.setStatus(EventStatus.COMPLETED);
        events.save(e);
        BigDecimal totalExpense = expenses.findByTenantIdAndEventId(e.getTenantId(), id)
                .stream().map(EventExpense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        long members = users.findByTenantIdAndEnabledTrue(e.getTenantId()).size();
        if (members == 0) members = 1;
        BigDecimal share = totalExpense.divide(BigDecimal.valueOf(members), 2, RoundingMode.HALF_UP);
        return new EventSettlementResponse(id, totalExpense, (int) members, share);
    }

    @Transactional
    public void addImage(UUID id, EventImageRequest r) {
        CommunityEvent e = owned(id);
        String type = r.getContentType().toLowerCase(Locale.ENGLISH);
        if (!type.equals("image/jpeg") && !type.equals("image/png")) {
            throw new IllegalArgumentException("Only JPEG and PNG event images are supported");
        }
        EventImage image = new EventImage();
        image.setTenantId(e.getTenantId());
        image.setEventId(id);
        image.setFileName(r.getFileName());
        image.setContentType(r.getContentType());
        image.setFileSize(r.getFileSize());
        image.setStorageKey(r.getStorageKey());
        image.setCreatedAt(Instant.now());
        images.save(image);
    }

    private void notifyResidents(CommunityEvent e) {
        users.findByTenantIdAndEnabledTrue(e.getTenantId()).stream()
                .filter(u -> !u.getId().equals(e.getCreatedBy()))
                .forEach(u -> {
                    Notification n = new Notification();
                    n.setTenantId(e.getTenantId());
                    n.setUserId(u.getId());
                    n.setTitle("New community event");
                    n.setMessage(e.getTitle() + " is now published");
                    n.setCreatedAt(Instant.now());
                    notifications.save(n);
                });
    }

    private CommunityEvent owned(UUID id) {
        return events.findById(id)
                .filter(e -> TenantContext.requireTenantId().equals(e.getTenantId()))
                .orElseThrow(() -> new ResourceNotFoundException("Event not found"));
    }

    private EventResponse out(CommunityEvent e) {
        UUID tenantId = TenantContext.requireTenantId();
        BigDecimal collected = contributions.findByTenantIdAndEventId(tenantId, e.getId())
                .stream().map(EventContribution::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal spent = expenses.findByTenantIdAndEventId(tenantId, e.getId())
                .stream().map(EventExpense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        collected = money(collected);
        spent = money(spent);

        List<EventResponse.ParticipantDetail> participantList = buildParticipants(tenantId, e.getId());
        int attendeeCount = (int) participantList.stream()
                .filter(p -> p.getType() == EventParticipationType.ATTENDANCE).count();
        int volunteerCount = (int) participantList.stream()
                .filter(p -> p.getType() == EventParticipationType.VOLUNTEER).count();

        return new EventResponse(
                e.getId(), e.getTitle(), e.getDescription(),
                e.getStartsAt(), e.getEndsAt(), e.getBudget(), e.getStatus(),
                collected, money(e.getBudget().subtract(collected)),
                spent, money(e.getBudget().subtract(spent)),
                attendeeCount, volunteerCount, participantList);
    }

    private List<EventResponse.ParticipantDetail> buildParticipants(UUID tenantId, UUID eventId) {
        List<EventParticipation> rows = participations.findByTenantIdAndEventIdOrderByCreatedAtAsc(tenantId, eventId);
        if (rows.isEmpty()) {
            return List.of();
        }
        Map<UUID, UserAccount> userMap = users.findByTenantIdOrderByFullNameAsc(tenantId).stream()
                .collect(Collectors.toMap(UserAccount::getId, u -> u, (a, b) -> a));
        Map<UUID, String> villaMap = villas == null
                ? Map.of()
                : villas.findByTenantIdOrderByVillaNumberAsc(tenantId).stream()
                .collect(Collectors.toMap(Villa::getId, Villa::getVillaNumber, (a, b) -> a));

        return rows.stream().map(p -> {
            UserAccount u = userMap.get(p.getResidentId());
            String fullName = u != null ? u.getFullName() : "Resident";
            String villaNumber = (u != null && u.getVillaId() != null)
                    ? villaMap.getOrDefault(u.getVillaId(), "")
                    : "";
            return new EventResponse.ParticipantDetail(
                    p.getResidentId(),
                    fullName,
                    villaNumber,
                    p.getType(),
                    p.getCreatedAt());
        }).collect(Collectors.toList());
    }

    private BigDecimal money(BigDecimal x) {
        return x.setScale(2, RoundingMode.HALF_UP);
    }
}
