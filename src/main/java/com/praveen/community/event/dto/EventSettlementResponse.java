package com.praveen.community.event.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class EventSettlementResponse {
    private UUID eventId;
    private BigDecimal totalExpense;
    private int memberCount;
    private BigDecimal perMemberShare;

    public EventSettlementResponse(UUID eventId, BigDecimal totalExpense, int memberCount, BigDecimal perMemberShare) {
        this.eventId = eventId;
        this.totalExpense = totalExpense;
        this.memberCount = memberCount;
        this.perMemberShare = perMemberShare;
    }

    public UUID getEventId() { return eventId; }
    public BigDecimal getTotalExpense() { return totalExpense; }
    public int getMemberCount() { return memberCount; }
    public BigDecimal getPerMemberShare() { return perMemberShare; }
}
