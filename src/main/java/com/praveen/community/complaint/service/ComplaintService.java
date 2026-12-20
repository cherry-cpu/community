package com.praveen.community.complaint.service;

import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.complaint.dto.ComplaintAttachmentRequest;
import com.praveen.community.complaint.dto.ComplaintRequest;
import com.praveen.community.complaint.dto.ComplaintResponse;
import com.praveen.community.complaint.dto.ComplaintUpdateRequest;
import com.praveen.community.complaint.entity.Complaint;
import com.praveen.community.complaint.entity.ComplaintAttachment;
import com.praveen.community.complaint.entity.ComplaintStatus;
import com.praveen.community.complaint.repository.ComplaintAttachmentRepository;
import com.praveen.community.complaint.repository.ComplaintRepository;
import com.praveen.community.entity.AuditLog;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.repository.AuditLogRepository;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service @RequiredArgsConstructor
public class ComplaintService {
 private final ComplaintRepository repository;
 private final ComplaintAttachmentRepository attachments;
 private final UserAccountRepository users;
 private final NotificationRepository notifications;
 private final com.praveen.community.repository.AuditLogRepository audits;

 @Transactional public ComplaintResponse create(UUID user, ComplaintRequest request) {
  Instant now=Instant.now(); Complaint c=new Complaint(); c.setTenantId(TenantContext.requireTenantId()); c.setTicketNumber("CMP-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(Locale.ENGLISH)); c.setCreatedBy(user);
  c.setCategory(request.getCategory()); c.setDescription(request.getDescription()); c.setStatus(ComplaintStatus.OPEN);
  c.setCreatedAt(now); c.setUpdatedAt(now); c.setSlaDueAt(now.plus(72, ChronoUnit.HOURS));
  Complaint saved=repository.save(c); audit(user,"COMPLAINT_CREATED",saved.getId()); return out(saved);
 }
 public List<ComplaintResponse> list(UUID user){return repository.findByTenantIdAndCreatedByOrderByCreatedAtDesc(TenantContext.requireTenantId(),user).stream().map(this::out).collect(Collectors.toList());}
 public List<ComplaintResponse> adminList(){return repository.findByTenantIdOrderByCreatedAtDesc(TenantContext.requireTenantId()).stream().map(this::out).collect(Collectors.toList());}

 @Transactional public ComplaintResponse update(UUID actor, UUID id, ComplaintUpdateRequest request){
  Complaint c=owned(id); ComplaintStatus old=c.getStatus();
  validateTransition(old,request.getStatus());
  if(request.getAssigneeId()!=null){users.findById(request.getAssigneeId()).filter(u->TenantContext.requireTenantId().equals(u.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Assignee not found"));c.setAssignedTo(request.getAssigneeId());}
  c.setStatus(request.getStatus()); c.setUpdatedAt(Instant.now()); Complaint saved=repository.save(c);
  audit(actor,"COMPLAINT_STATUS_"+request.getStatus(),id); notifyUser(c.getCreatedBy(),"Complaint updated","Complaint "+id+" is now "+request.getStatus());
  return out(saved);
 }
 @Transactional public void addAttachment(UUID actor, UUID id, ComplaintAttachmentRequest request){
  Complaint c=owned(id); if(!c.getCreatedBy().equals(actor)&&c.getAssignedTo()!=null&&!c.getAssignedTo().equals(actor)) throw new ResourceNotFoundException("Complaint not found");
  String type=request.getContentType().toLowerCase(Locale.ENGLISH); if(!type.equals("image/jpeg")&&!type.equals("image/png")&&!type.equals("application/pdf")) throw new IllegalArgumentException("Unsupported attachment type");
  ComplaintAttachment a=new ComplaintAttachment();a.setTenantId(TenantContext.requireTenantId());a.setComplaintId(id);a.setUploadedBy(actor);a.setFileName(request.getFileName());a.setContentType(request.getContentType());a.setFileSize(request.getFileSize());a.setStorageKey(request.getStorageKey());a.setCreatedAt(Instant.now());attachments.save(a);audit(actor,"COMPLAINT_ATTACHMENT_ADDED",id);
 }
 private Complaint owned(UUID id){return repository.findById(id).filter(c->TenantContext.requireTenantId().equals(c.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Complaint not found"));}
 private void validateTransition(ComplaintStatus from,ComplaintStatus to){if(from==to)return;boolean valid=(from==ComplaintStatus.OPEN&&(to==ComplaintStatus.ASSIGNED||to==ComplaintStatus.IN_PROGRESS))||(from==ComplaintStatus.ASSIGNED&&(to==ComplaintStatus.IN_PROGRESS||to==ComplaintStatus.OPEN))||(from==ComplaintStatus.IN_PROGRESS&&to==ComplaintStatus.RESOLVED)||(from==ComplaintStatus.RESOLVED&&to==ComplaintStatus.CLOSED);if(!valid)throw new IllegalArgumentException("Invalid complaint status transition");}
 private void notifyUser(UUID user,String title,String message){
  Notification n=new Notification();n.setTenantId(TenantContext.requireTenantId());n.setUserId(user);n.setTitle(title);n.setMessage(message);n.setCreatedAt(Instant.now());notifications.save(n);}
 private void audit(UUID actor,String action,UUID id){
  AuditLog a=new AuditLog();a.setTenantId(TenantContext.requireTenantId());a.setActorUserId(actor);a.setAction(action);a.setResourceType("COMPLAINT");a.setResourceId(id.toString());audits.save(a);}
 private ComplaintResponse out(Complaint c){return new ComplaintResponse(c.getId(),c.getTicketNumber(),c.getCategory(),c.getDescription(),c.getStatus(),c.getAssignedTo(),c.getSlaDueAt(),c.getCreatedAt(),c.getUpdatedAt());}
}
