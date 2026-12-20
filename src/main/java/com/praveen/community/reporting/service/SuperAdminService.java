package com.praveen.community.reporting.service;

import com.praveen.community.auth.dto.AdminUserRequest;
import com.praveen.community.auth.dto.AdminUserResponse;
import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.auth.service.AdminUserService;
import com.praveen.community.bulk.entity.BulkPurchase;
import com.praveen.community.bulk.entity.BulkPurchaseStatus;
import com.praveen.community.bulk.repository.BulkPurchaseRepository;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.complaint.entity.Complaint;
import com.praveen.community.complaint.entity.ComplaintStatus;
import com.praveen.community.complaint.repository.ComplaintRepository;
import com.praveen.community.finance.entity.MaintenanceBill;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.repository.MaintenanceBillRepository;
import com.praveen.community.visitor.entity.Parcel;
import com.praveen.community.visitor.entity.VisitorPass;
import com.praveen.community.visitor.repository.ParcelRepository;
import com.praveen.community.visitor.repository.VisitorPassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Cross-community Super Admin overview and filtering service.
 */
@Service
@RequiredArgsConstructor
public class SuperAdminService {
    private final CommunityRepository communityRepository;
    private final UserAccountRepository userRepository;
    private final VillaRepository villaRepository;
    private final ComplaintRepository complaintRepository;
    private final MaintenanceBillRepository billRepository;
    private final BulkPurchaseRepository bulkPurchaseRepository;
    private final VisitorPassRepository visitorPassRepository;
    private final ParcelRepository parcelRepository;
    private final AdminUserService adminUserService;

    public Map<String, Object> overview(UUID communityId) {
        List<Community> allCommunities = communityRepository.findAllByOrderByNameAsc();
        Map<UUID, String> communityNames = allCommunities.stream()
                .collect(Collectors.toMap(Community::getId, Community::getName, (a, b) -> a));

        List<UserAccount> allUsers = userRepository.findAllByOrderByFullNameAsc();
        List<Villa> allVillas = villaRepository.findAll();
        List<Complaint> allComplaints = complaintRepository.findAll();
        List<MaintenanceBill> allBills = billRepository.findAll();
        List<BulkPurchase> allBulkPurchases = bulkPurchaseRepository.findAll();
        List<VisitorPass> allVisitors = visitorPassRepository.findAll();
        List<Parcel> allParcels = parcelRepository.findAll();

        Map<UUID, String> villaNumbers = allVillas.stream()
                .collect(Collectors.toMap(Villa::getId, Villa::getVillaNumber, (a, b) -> a));

        List<Map<String, Object>> communitySummaries = allCommunities.stream().map(c -> {
            UUID id = c.getId();
            long userCount = allUsers.stream().filter(u -> id.equals(u.getTenantId())).count();
            long activeUserCount = allUsers.stream().filter(u -> id.equals(u.getTenantId()) && u.isEnabled()).count();
            long villaCount = allVillas.stream().filter(v -> id.equals(v.getTenantId())).count();
            long openComplaints = allComplaints.stream()
                    .filter(cmp -> id.equals(cmp.getTenantId())
                            && cmp.getStatus() != ComplaintStatus.RESOLVED
                            && cmp.getStatus() != ComplaintStatus.CLOSED)
                    .count();
            long openBulkPurchases = allBulkPurchases.stream()
                    .filter(bp -> id.equals(bp.getTenantId()) && bp.getStatus() == BulkPurchaseStatus.OPEN)
                    .count();
            BigDecimal totalDues = allBills.stream()
                    .filter(b -> id.equals(b.getTenantId()) && b.getStatus() != PaymentStatus.SUCCESS)
                    .map(MaintenanceBill::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal totalCollected = allBills.stream()
                    .filter(b -> id.equals(b.getTenantId()) && b.getStatus() == PaymentStatus.SUCCESS)
                    .map(MaintenanceBill::getAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            Map<String, Object> summary = new LinkedHashMap<>();
            summary.put("id", id);
            summary.put("name", c.getName());
            summary.put("code", c.getCode());
            summary.put("city", c.getCity());
            summary.put("address", c.getAddress());
            summary.put("active", c.isActive());
            summary.put("userCount", userCount);
            summary.put("activeUserCount", activeUserCount);
            summary.put("villaCount", villaCount);
            summary.put("openComplaints", openComplaints);
            summary.put("openBulkPurchases", openBulkPurchases);
            summary.put("totalDues", totalDues);
            summary.put("totalCollected", totalCollected);
            return summary;
        }).collect(Collectors.toList());

        List<AdminUserResponse> filteredUsers = allUsers.stream()
                .filter(u -> communityId == null || communityId.equals(u.getTenantId()))
                .map(u -> adminUserService.toResponse(u, communityNames.get(u.getTenantId()), villaNumbers))
                .collect(Collectors.toList());

        List<Map<String, Object>> filteredVillas = allVillas.stream()
                .filter(v -> communityId == null || communityId.equals(v.getTenantId()))
                .map(v -> Map.<String, Object>of(
                        "id", v.getId(),
                        "tenantId", v.getTenantId(),
                        "communityName", communityNames.getOrDefault(v.getTenantId(), ""),
                        "villaNumber", v.getVillaNumber(),
                        "active", v.isActive()))
                .collect(Collectors.toList());

        List<Map<String, Object>> filteredComplaints = allComplaints.stream()
                .filter(cmp -> communityId == null || communityId.equals(cmp.getTenantId()))
                .map(cmp -> Map.<String, Object>of(
                        "id", cmp.getId(),
                        "tenantId", cmp.getTenantId(),
                        "communityName", communityNames.getOrDefault(cmp.getTenantId(), ""),
                        "ticketNumber", cmp.getTicketNumber(),
                        "category", cmp.getCategory(),
                        "description", cmp.getDescription(),
                        "status", cmp.getStatus().name(),
                        "createdAt", cmp.getCreatedAt()))
                .collect(Collectors.toList());

        List<Map<String, Object>> filteredBills = allBills.stream()
                .filter(b -> communityId == null || communityId.equals(b.getTenantId()))
                .map(b -> Map.<String, Object>of(
                        "id", b.getId(),
                        "tenantId", b.getTenantId(),
                        "communityName", communityNames.getOrDefault(b.getTenantId(), ""),
                        "billingPeriod", b.getBillingPeriod(),
                        "amount", b.getAmount(),
                        "status", b.getStatus().name(),
                        "dueDate", b.getDueDate()))
                .collect(Collectors.toList());

        List<Map<String, Object>> filteredBulk = allBulkPurchases.stream()
                .filter(bp -> communityId == null || communityId.equals(bp.getTenantId()))
                .map(bp -> Map.<String, Object>of(
                        "id", bp.getId(),
                        "tenantId", bp.getTenantId(),
                        "communityName", communityNames.getOrDefault(bp.getTenantId(), ""),
                        "title", bp.getTitle(),
                        "category", bp.getCategory(),
                        "unitPrice", bp.getUnitPrice(),
                        "status", bp.getStatus().name()))
                .collect(Collectors.toList());

        long filteredVisitorCount = allVisitors.stream()
                .filter(v -> communityId == null || communityId.equals(v.getTenantId())).count();
        long filteredParcelCount = allParcels.stream()
                .filter(p -> communityId == null || communityId.equals(p.getTenantId())).count();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("selectedCommunityId", communityId);
        result.put("communities", communitySummaries);
        result.put("users", filteredUsers);
        result.put("villas", filteredVillas);
        result.put("complaints", filteredComplaints);
        result.put("bills", filteredBills);
        result.put("bulkPurchases", filteredBulk);
        result.put("visitorCount", filteredVisitorCount);
        result.put("parcelCount", filteredParcelCount);
        return result;
    }

    @Transactional
    public AdminUserResponse createAccount(AdminUserRequest request) {
        if (request.getCommunityId() == null) {
            throw new IllegalArgumentException("communityId is required");
        }
        communityRepository.findById(request.getCommunityId())
                .orElseThrow(() -> new IllegalArgumentException("Community not found"));
        return adminUserService.createForTenant(request.getCommunityId(), request, true);
    }
}
