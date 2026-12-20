package com.praveen.community.poll.service;

import com.praveen.community.poll.dto.VoteRequest;
import com.praveen.community.poll.entity.CommunityPoll;
import com.praveen.community.poll.entity.PollOption;
import com.praveen.community.poll.entity.PollStatus;
import com.praveen.community.poll.entity.PollVote;
import com.praveen.community.poll.repository.CommunityPollRepository;
import com.praveen.community.poll.repository.PollOptionRepository;
import com.praveen.community.poll.repository.PollVoteRepository;
import com.praveen.community.tenant.TenantContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PollServiceTest {
    @Mock
    CommunityPollRepository polls;
    @Mock
    PollOptionRepository options;
    @Mock
    PollVoteRepository votes;

    @AfterEach
    void clear() {
        TenantContext.clear();
    }

    @Test
    void singleChoiceRejectsSecondVote() {
        UUID t = UUID.randomUUID(), id = UUID.randomUUID(), u = UUID.randomUUID(), option = UUID.randomUUID();
        TenantContext.setTenantId(t);
        CommunityPoll p = poll(t, id);
        PollOption o = new PollOption();
        o.setId(option);
        o.setTenantId(t);
        o.setPollId(id);
        when(polls.findById(id)).thenReturn(Optional.of(p));
        when(options.findByTenantIdAndPollIdOrderByDisplayOrderAsc(t, id)).thenReturn(Collections.singletonList(o));
        PollVote existing = new PollVote();
        when(votes.findByTenantIdAndPollIdAndVoterKey(eq(t), eq(id), anyString()))
                .thenReturn(Collections.singletonList(existing));

        VoteRequest r = new VoteRequest();
        r.setOptionIds(Collections.singletonList(option));
        assertThrows(IllegalArgumentException.class, () -> new PollService(polls, options, votes).vote(u, id, r));
        verify(votes, never()).save(any());
    }

    @Test
    void closedPollRejectsVote() {
        UUID t = UUID.randomUUID(), id = UUID.randomUUID();
        TenantContext.setTenantId(t);
        CommunityPoll p = poll(t, id);
        p.setStatus(PollStatus.CLOSED);
        when(polls.findById(id)).thenReturn(Optional.of(p));

        VoteRequest r = new VoteRequest();
        r.setOptionIds(Collections.singletonList(UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class,
                () -> new PollService(polls, options, votes).vote(UUID.randomUUID(), id, r));
    }

    private CommunityPoll poll(UUID t, UUID id) {
        CommunityPoll p = new CommunityPoll();
        p.setTenantId(t);
        p.setId(id);
        p.setStatus(PollStatus.OPEN);
        p.setQuestion("Question");
        return p;
    }
}
