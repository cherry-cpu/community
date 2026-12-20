package com.praveen.community.complaint.dto;
import com.praveen.community.complaint.entity.ComplaintStatus;
import lombok.AllArgsConstructor; import lombok.Getter; import java.time.Instant; import java.util.UUID;
@Getter @AllArgsConstructor public class ComplaintResponse { private UUID id; private String ticketNumber; private String category; private String description; private ComplaintStatus status; private UUID assignedTo; private Instant slaDueAt; private Instant createdAt; private Instant updatedAt; }
