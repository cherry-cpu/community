package com.praveen.community.poll.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.NotEmpty; import java.util.List; import java.util.UUID;
@Getter @Setter public class VoteRequest { @NotEmpty private List<UUID> optionIds; }
