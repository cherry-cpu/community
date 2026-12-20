package com.praveen.community.poll.dto;
import com.praveen.community.poll.entity.PollStatus;
import lombok.AllArgsConstructor; import lombok.Getter; import java.time.Instant; import java.util.List; import java.util.UUID;
@Getter @AllArgsConstructor public class PollResponse { private UUID id; private String question; private boolean anonymousVoting; private boolean multipleChoice; private PollStatus status; private Instant closesAt; private List<OptionResult> options;
 @Getter @AllArgsConstructor public static class OptionResult { private UUID id; private String label; private long votes; }
}
