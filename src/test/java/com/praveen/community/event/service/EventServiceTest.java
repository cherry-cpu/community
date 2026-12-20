package com.praveen.community.event.service;
import com.praveen.community.event.entity.CommunityEvent;
import com.praveen.community.event.entity.EventContribution;
import com.praveen.community.event.entity.EventExpense;
import com.praveen.community.event.entity.EventParticipation;
import com.praveen.community.event.entity.EventParticipationType;
import com.praveen.community.event.entity.EventStatus;
import com.praveen.community.event.repository.*;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.event.dto.EventContributionRequest;
import com.praveen.community.event.dto.EventResponse;
import com.praveen.community.notification.repository.NotificationRepository;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.Mock; import org.mockito.junit.jupiter.MockitoExtension; import java.math.BigDecimal; import java.time.Instant; import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class EventServiceTest {
 @Mock
 CommunityEventRepository events; @Mock
    EventContributionRepository contributions; @Mock
    EventExpenseRepository expenses; @Mock
    EventParticipationRepository participations; @Mock
    EventImageRepository images; @Mock
    UserAccountRepository users; @Mock
    NotificationRepository notifications;
 @AfterEach void clear(){
     TenantContext.clear();}
 @Test void dashboardReconcilesCollectionsAndExpenses(){UUID t=UUID.randomUUID(),id=UUID.randomUUID();TenantContext.setTenantId(t);
     CommunityEvent e=event(t,id);when(events.findById(id)).thenReturn(Optional.of(e));
     EventContribution c=new EventContribution();c.setAmount(new BigDecimal("60.00"));
     EventExpense x=new EventExpense();x.setAmount(new BigDecimal("25.00"));when(contributions.findByTenantIdAndEventId(t,id)).thenReturn(Collections.singletonList(c));when(expenses.findByTenantIdAndEventId(t,id)).thenReturn(Collections.singletonList(x));        EventResponse r = new EventService(events, contributions, expenses, participations, images, users, notifications).contribute(UUID.randomUUID(), id, contribution());
        assertEquals(new BigDecimal("60.00"), r.getCollected());
        assertEquals(new BigDecimal("40.00"), r.getPending());
        assertEquals(new BigDecimal("25.00"), r.getSpent());
        assertEquals(new BigDecimal("75.00"), r.getRemaining());
    }

    @Test
    void listEvents_populatesParticipantDetails() {
        UUID t = UUID.randomUUID(), id = UUID.randomUUID(), u = UUID.randomUUID();
        TenantContext.setTenantId(t);
        CommunityEvent e = event(t, id);
        EventParticipation ep = new EventParticipation();
        ep.setTenantId(t);
        ep.setEventId(id);
        ep.setResidentId(u);
        ep.setType(EventParticipationType.ATTENDANCE);
        ep.setCreatedAt(Instant.now());

        com.praveen.community.auth.entity.UserAccount user = new com.praveen.community.auth.entity.UserAccount();
        user.setId(u);
        user.setTenantId(t);
        user.setFullName("John Resident");

        when(events.findByTenantIdOrderByStartsAtAsc(t)).thenReturn(Collections.singletonList(e));
        when(participations.findByTenantIdAndEventIdOrderByCreatedAtAsc(t, id)).thenReturn(Collections.singletonList(ep));
        when(users.findByTenantIdOrderByFullNameAsc(t)).thenReturn(Collections.singletonList(user));

        List<EventResponse> list = new EventService(events, contributions, expenses, participations, images, users, notifications).list();
        assertEquals(1, list.size());
        assertEquals(1, list.get(0).getAttendeeCount());
        assertEquals("John Resident", list.get(0).getParticipants().get(0).getFullName());
    }
 @Test void duplicateAttendanceIsIdempotent(){UUID t=UUID.randomUUID(),id=UUID.randomUUID(),u=UUID.randomUUID();TenantContext.setTenantId(t);when(events.findById(id)).thenReturn(Optional.of(event(t,id)));when(participations.findByTenantIdAndEventIdAndResidentIdAndType(t,id,u, EventParticipationType.ATTENDANCE)).thenReturn(Optional.of(new EventParticipation())); new EventService(events,contributions,expenses,participations,images,users,notifications).participate(u,id,EventParticipationType.ATTENDANCE);verify(participations,never()).save(any());}
 private CommunityEvent event(UUID t,UUID id){CommunityEvent e=new CommunityEvent();e.setTenantId(t);e.setId(id);e.setStatus(EventStatus.PUBLISHED);e.setBudget(new BigDecimal("100.00"));e.setTitle("Festival");e.setDescription("Community event");e.setStartsAt(Instant.now());e.setEndsAt(Instant.now().plusSeconds(3600));return e;}
 private EventContributionRequest contribution(){EventContributionRequest r=new EventContributionRequest();r.setAmount(new BigDecimal("60.00"));return r;}
}
