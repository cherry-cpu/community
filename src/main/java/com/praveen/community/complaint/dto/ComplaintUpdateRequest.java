package com.praveen.community.complaint.dto;
import com.praveen.community.complaint.entity.ComplaintStatus;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.NotNull; import java.util.UUID;
@Getter @Setter public class ComplaintUpdateRequest { @NotNull private ComplaintStatus status; private UUID assigneeId; }
