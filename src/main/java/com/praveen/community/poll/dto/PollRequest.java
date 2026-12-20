package com.praveen.community.poll.dto;
import lombok.Getter; import lombok.Setter; import jakarta.validation.constraints.*; import java.time.Instant; import java.util.List;
@Getter @Setter public class PollRequest { @NotBlank @Size(max=200) private String question; @NotEmpty @Size(min=2,max=20) private List<@NotBlank @Size(max=200) String> options; private boolean anonymousVoting; private boolean multipleChoice; private Instant closesAt; }
