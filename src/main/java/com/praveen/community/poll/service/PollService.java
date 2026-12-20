package com.praveen.community.poll.service;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.poll.dto.*; import com.praveen.community.poll.entity.*; import com.praveen.community.poll.repository.*;
import com.praveen.community.poll.dto.PollRequest;
import com.praveen.community.poll.dto.PollResponse;
import com.praveen.community.poll.dto.VoteRequest;
import com.praveen.community.poll.entity.CommunityPoll;
import com.praveen.community.poll.entity.PollOption;
import com.praveen.community.poll.entity.PollStatus;
import com.praveen.community.poll.entity.PollVote;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.poll.repository.CommunityPollRepository;
import com.praveen.community.poll.repository.PollOptionRepository;
import com.praveen.community.poll.repository.PollVoteRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.nio.charset.StandardCharsets; import java.security.MessageDigest; import java.time.Instant; import java.util.*; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor public class PollService {
 private final CommunityPollRepository polls;
 private final PollOptionRepository options;
 private final PollVoteRepository votes;

    @Transactional public PollResponse create(UUID user, PollRequest r){if(r.getClosesAt()!=null&&!r.getClosesAt().isAfter(Instant.now()))throw new IllegalArgumentException("Poll close time must be in the future");
     CommunityPoll p=new CommunityPoll();p.setTenantId(TenantContext.requireTenantId());p.setCreatedBy(user);p.setQuestion(r.getQuestion());p.setAnonymousVoting(r.isAnonymousVoting());p.setMultipleChoice(r.isMultipleChoice());p.setClosesAt(r.getClosesAt());p.setStatus(PollStatus.OPEN);p.setCreatedAt(Instant.now());p=polls.save(p);int i=0;for(String label:r.getOptions()){
         PollOption o=new PollOption();o.setTenantId(p.getTenantId());o.setPollId(p.getId());o.setLabel(label);o.setDisplayOrder(i++);options.save(o);}return result(p);}
 public List<PollResponse> list(){return polls.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId()).stream().map(this::result).collect(Collectors.toList());}
 @Transactional public PollResponse vote(UUID user, UUID id, VoteRequest r){CommunityPoll p=owned(id);if(p.getStatus()!=PollStatus.OPEN||p.getClosesAt()!=null&&!Instant.now().isBefore(p.getClosesAt()))throw new IllegalArgumentException("Poll is closed");List<UUID> ids=new ArrayList<>(new LinkedHashSet<>(r.getOptionIds()));if(!p.isMultipleChoice()&&ids.size()!=1)throw new IllegalArgumentException("Select exactly one option");List<PollOption> valid=options.findByTenantIdAndPollIdOrderByDisplayOrderAsc(TenantContext.requireTenantId(),id);Set<UUID> validIds=valid.stream().map(PollOption::getId).collect(Collectors.toSet());if(!validIds.containsAll(ids))throw new IllegalArgumentException("Invalid poll option");String key=hash(TenantContext.requireTenantId()+":"+user);if(!votes.findByTenantIdAndPollIdAndVoterKey(TenantContext.requireTenantId(),id,key).isEmpty())throw new IllegalArgumentException("User has already voted");for(UUID optionId:ids){
     PollVote v=new PollVote();v.setTenantId(p.getTenantId());v.setPollId(id);v.setOptionId(optionId);v.setVoterKey(key);v.setCreatedAt(Instant.now());votes.save(v);}return result(p);}
 @Transactional public PollResponse close(UUID id){CommunityPoll p=owned(id);p.setStatus(PollStatus.CLOSED);return result(polls.save(p));}
 private CommunityPoll owned(UUID id){return polls.findById(id).filter(p->TenantContext.requireTenantId().equals(p.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Poll not found"));}
 private PollResponse result(CommunityPoll p){List<PollResponse.OptionResult> rows=options.findByTenantIdAndPollIdOrderByDisplayOrderAsc(TenantContext.requireTenantId(),p.getId()).stream().map(o->new PollResponse.OptionResult(o.getId(),o.getLabel(),votes.countByTenantIdAndPollIdAndOptionId(TenantContext.requireTenantId(),p.getId(),o.getId()))).collect(Collectors.toList());return new PollResponse(p.getId(),p.getQuestion(),p.isAnonymousVoting(),p.isMultipleChoice(),p.getStatus(),p.getClosesAt(),rows);}
 private String hash(String value){try{byte[] bytes=MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));StringBuilder out=new StringBuilder();for(byte b:bytes)out.append(String.format("%02x",b));return out.toString();}catch(Exception ex){throw new IllegalStateException("Unable to create voter key",ex);}}
}
