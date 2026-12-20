package com.praveen.community.config;

import com.praveen.community.auth.entity.UserAccount;
import com.praveen.community.auth.entity.UserRole;
import com.praveen.community.auth.repository.UserAccountRepository;
import com.praveen.community.community.entity.Community;
import com.praveen.community.community.entity.Villa;
import com.praveen.community.community.repository.CommunityRepository;
import com.praveen.community.community.repository.VillaRepository;
import com.praveen.community.bulk.entity.BulkPurchase;
import com.praveen.community.bulk.entity.BulkPurchaseParticipation;
import com.praveen.community.bulk.entity.BulkPurchaseStatus;
import com.praveen.community.bulk.repository.BulkPurchaseParticipationRepository;
import com.praveen.community.bulk.repository.BulkPurchaseRepository;
import com.praveen.community.complaint.entity.Complaint;
import com.praveen.community.complaint.entity.ComplaintStatus;
import com.praveen.community.complaint.repository.ComplaintRepository;
import com.praveen.community.event.entity.*;
import com.praveen.community.event.repository.CommunityEventRepository;
import com.praveen.community.event.repository.EventContributionRepository;
import com.praveen.community.event.repository.EventExpenseRepository;
import com.praveen.community.event.repository.EventParticipationRepository;
import com.praveen.community.finance.entity.Contribution;
import com.praveen.community.finance.entity.MaintenanceBill;
import com.praveen.community.finance.entity.PaymentStatus;
import com.praveen.community.finance.entity.PaymentTransaction;
import com.praveen.community.finance.repository.ContributionRepository;
import com.praveen.community.finance.repository.MaintenanceBillRepository;
import com.praveen.community.finance.repository.PaymentTransactionRepository;
import com.praveen.community.marketplace.entity.ListingStatus;
import com.praveen.community.marketplace.entity.MarketplaceListing;
import com.praveen.community.marketplace.entity.VendorProfile;
import com.praveen.community.marketplace.repository.MarketplaceListingRepository;
import com.praveen.community.marketplace.repository.VendorProfileRepository;
import com.praveen.community.notification.entity.Notice;
import com.praveen.community.notification.entity.NoticeCategory;
import com.praveen.community.notification.entity.Notification;
import com.praveen.community.notification.repository.NoticeRepository;
import com.praveen.community.notification.repository.NotificationRepository;
import com.praveen.community.poll.entity.CommunityPoll;
import com.praveen.community.poll.entity.PollOption;
import com.praveen.community.poll.entity.PollStatus;
import com.praveen.community.poll.repository.CommunityPollRepository;
import com.praveen.community.poll.repository.PollOptionRepository;
import com.praveen.community.repository.AuditLogRepository;
import com.praveen.community.rewards.entity.RewardCatalogItem;
import com.praveen.community.rewards.entity.RewardEntryType;
import com.praveen.community.rewards.entity.RewardPointLedger;
import com.praveen.community.rewards.repository.RewardCatalogRepository;
import com.praveen.community.rewards.repository.RewardPointLedgerRepository;
import com.praveen.community.visitor.entity.*;
import com.praveen.community.visitor.repository.ParcelRepository;
import com.praveen.community.visitor.repository.ParcelStatusEventRepository;
import com.praveen.community.visitor.repository.VisitorPassRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

/**
 * Seeds sample data on startup when the database is empty.
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final CommunityRepository communityRepo;
    private final VillaRepository villaRepo;
    private final UserAccountRepository userRepo;
    private final PasswordEncoder passwordEncoder;
    private final NoticeRepository noticeRepo;
    private final NotificationRepository notificationRepo;
    private final MaintenanceBillRepository billRepo;
    private final PaymentTransactionRepository paymentRepo;
    private final ContributionRepository contributionRepo;
    private final VisitorPassRepository visitorRepo;
    private final ParcelRepository parcelRepo;
    private final ParcelStatusEventRepository parcelEventRepo;
    private final ComplaintRepository complaintRepo;
    private final BulkPurchaseRepository bulkRepo;
    private final BulkPurchaseParticipationRepository bulkParticipationRepo;
    private final CommunityEventRepository eventRepo;
    private final EventContributionRepository eventContributionRepo;
    private final EventExpenseRepository eventExpenseRepo;
    private final EventParticipationRepository eventParticipationRepo;
    private final MarketplaceListingRepository listingRepo;
    private final VendorProfileRepository vendorRepo;
    private final CommunityPollRepository pollRepo;
    private final PollOptionRepository pollOptionRepo;
    private final RewardCatalogRepository rewardCatalogRepo;
    private final RewardPointLedgerRepository rewardLedgerRepo;
    private final AuditLogRepository auditRepo;

    // Fixed UUIDs for predictable references
    private static final UUID TENANT_ID = UUID.fromString("11111111-1111-1111-1111-111111111111");

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureDefaultCommunity();
        if (userRepo.count() > 0) {
            ensureVillasVendorAndActiveSamplePurchases();
            log.info("Database already contains data, skipping full seed.");
            return;
        }
        log.info("Seeding sample data...");
        seed();
        ensureVillasVendorAndActiveSamplePurchases();
        log.info("Sample data seeded successfully!");
    }

    private void ensureVillasVendorAndActiveSamplePurchases() {
        List<Villa> existingVillas = villaRepo.findByTenantIdOrderByVillaNumberAsc(TENANT_ID);
        Villa a101 = existingVillas.stream().filter(v -> "A-101".equalsIgnoreCase(v.getVillaNumber())).findFirst().orElse(null);
        Villa b205 = existingVillas.stream().filter(v -> "B-205".equalsIgnoreCase(v.getVillaNumber())).findFirst().orElse(null);
        if (existingVillas.isEmpty()) {
            a101 = villa("A-101");
            villa("A-102");
            b205 = villa("B-205");
            villa("C-301");
        }
        if (a101 != null) {
            final UUID a101Id = a101.getId();
            userRepo.findByTenantIdAndEmailIgnoreCase(TENANT_ID, "john@community.com")
                    .filter(u -> u.getVillaId() == null)
                    .ifPresent(u -> { u.setVillaId(a101Id); userRepo.save(u); });
        }
        if (b205 != null) {
            final UUID b205Id = b205.getId();
            userRepo.findByTenantIdAndEmailIgnoreCase(TENANT_ID, "meera@community.com")
                    .filter(u -> u.getVillaId() == null)
                    .ifPresent(u -> { u.setVillaId(b205Id); userRepo.save(u); });
        }
        if (userRepo.findByTenantIdAndEmailIgnoreCase(TENANT_ID, "vendor@community.com").isEmpty()) {
            UserAccount vendorUser = user(
                    "Fresh Bakes Vendor",
                    "vendor@community.com",
                    "9000000009",
                    null,
                    passwordEncoder.encode("password"),
                    UserRole.VENDOR);
            vendor(vendorUser.getId(), "Fresh Bakes", "FOOD", "9000000009", true);
        }
        Instant now = Instant.now();
        bulkRepo.findByTenantIdOrderByCreatedAtDesc(TENANT_ID).forEach(bp -> {
            if (bp.getStatus() == BulkPurchaseStatus.OPEN && !now.isBefore(bp.getDeadline())
                    && ("Organic Mangoes".equals(bp.getTitle()) || "Water Purifier Filters".equals(bp.getTitle()))) {
                bp.setDeadline(now.plus(30, ChronoUnit.DAYS));
                bulkRepo.save(bp);
            }
        });
    }

    private Villa villa(String number) {
        Villa v = new Villa();
        v.setTenantId(TENANT_ID);
        v.setVillaNumber(number);
        v.setActive(true);
        return villaRepo.save(v);
    }

    private void ensureDefaultCommunity() {
        if (communityRepo.findById(TENANT_ID).isPresent()) {
            return;
        }
        Community community = new Community();
        community.setId(TENANT_ID);
        community.setName("Greenwood Villas");
        community.setCode("greenwood");
        community.setCity("Hyderabad");
        community.setAddress("100 Villa Boulevard");
        community.setActive(true);
        communityRepo.save(community);
    }

    private void seed() {
        Instant now = Instant.now();
        String hash = passwordEncoder.encode("password");

        // ── Users ──────────────────────────────────────────────────────────
        UserAccount superAdmin = user("Super Admin", "superadmin@community.com", "9000000001", null, hash, UserRole.SUPER_ADMIN);
        UserAccount communityAdmin = user("Priya Sharma", "admin@community.com", "9000000002", null, hash, UserRole.COMMUNITY_ADMIN);
        UserAccount security = user("Sam Security", "security@community.com", "9000000003", null, hash, UserRole.SECURITY);
        UserAccount resident1 = user("John Resident", "john@community.com", "9000000004", null, hash, UserRole.RESIDENT);
        UserAccount resident2 = user("Meera Patel", "meera@community.com", "9000000005", null, hash, UserRole.RESIDENT);
        UserAccount resident3 = user("Arjun Kumar", "arjun@community.com", "9000000006", null, hash, UserRole.RESIDENT);
        UserAccount resident4 = user("Sanya Gupta", "sanya@community.com", "9000000007", null, hash, UserRole.RESIDENT);
        UserAccount resident5 = user("Ravi Desai", "ravi@community.com", "9000000008", null, hash, UserRole.RESIDENT);

        // ── Notices ────────────────────────────────────────────────────────
        notice("Water Supply Maintenance", "Water will be cut off for maintenance from 2 PM to 4 PM today.", NoticeCategory.WATER, communityAdmin.getId());
        notice("Security Alert", "Please keep gates locked after 10 PM. New CCTV cameras are being installed.", NoticeCategory.SECURITY, communityAdmin.getId());
        notice("Diwali Celebration Announcement", "The community Diwali celebration is scheduled for Nov 12th at the clubhouse. All are invited!", NoticeCategory.COMMUNITY, communityAdmin.getId());
        notice("Electricity Load Shedding", "Expected power cuts from 1 PM to 3 PM this Saturday due to transformer maintenance.", NoticeCategory.ELECTRICITY, communityAdmin.getId());
        notice("Emergency Drill", "Fire safety drill scheduled for next Monday at 10 AM. Please participate.", NoticeCategory.EMERGENCY, communityAdmin.getId());
        notice("Plumbing Repair Notice", "Common area plumbing repair work starts next week. Temporary water disruptions possible.", NoticeCategory.MAINTENANCE, superAdmin.getId());

        // ── Notifications ──────────────────────────────────────────────────
        notification(resident1.getId(), "Welcome!", "Welcome to the Villa Community App. Explore features from the home screen.");
        notification(resident1.getId(), "Bill Due", "Your October maintenance bill of ₹1500 is due in 7 days.");
        notification(resident2.getId(), "Welcome!", "Welcome to the Villa Community App.");
        notification(resident2.getId(), "Event Published", "New Year Party event has been published. Check it out!");
        notification(resident3.getId(), "Parcel Arrived", "You have a new parcel from Amazon. Check the Parcels section.");

        // ── Maintenance Bills ──────────────────────────────────────────────
        bill(resident1.getId(), "October 2026", new BigDecimal("1500.00"), new BigDecimal("200.00"), new BigDecimal("300.00"), BigDecimal.ZERO, LocalDate.now().plusDays(7), PaymentStatus.PENDING);
        bill(resident2.getId(), "October 2026", new BigDecimal("1800.00"), new BigDecimal("250.00"), new BigDecimal("350.00"), BigDecimal.ZERO, LocalDate.now().plusDays(7), PaymentStatus.PENDING);
        bill(resident3.getId(), "October 2026", new BigDecimal("1200.00"), new BigDecimal("180.00"), new BigDecimal("220.00"), BigDecimal.ZERO, LocalDate.now().plusDays(7), PaymentStatus.SUCCESS);
        bill(resident1.getId(), "September 2026", new BigDecimal("1450.00"), new BigDecimal("190.00"), new BigDecimal("280.00"), new BigDecimal("50.00"), LocalDate.now().minusDays(23), PaymentStatus.SUCCESS);
        bill(resident4.getId(), "October 2026", new BigDecimal("1650.00"), new BigDecimal("210.00"), new BigDecimal("290.00"), BigDecimal.ZERO, LocalDate.now().plusDays(7), PaymentStatus.PENDING);

        // ── Payment Transactions ───────────────────────────────────────────
        PaymentTransaction p1 = payment(resident3.getId(), new BigDecimal("1200.00"), "idem-oct-r3", "MOCK-001", PaymentStatus.SUCCESS);
        PaymentTransaction p2 = payment(resident1.getId(), new BigDecimal("1450.00"), "idem-sep-r1", "MOCK-002", PaymentStatus.SUCCESS);

        // ── Contributions ──────────────────────────────────────────────────
        contribution(resident1.getId(), "Diwali Festival Fund", new BigDecimal("500.00"), LocalDate.now().plusDays(10), PaymentStatus.SUCCESS);
        contribution(resident2.getId(), "Diwali Festival Fund", new BigDecimal("500.00"), LocalDate.now().plusDays(10), PaymentStatus.PENDING);
        contribution(communityAdmin.getId(), "Garden Renovation Fund", new BigDecimal("2000.00"), LocalDate.now().plusDays(30), PaymentStatus.PENDING);

        // ── Visitor Passes ─────────────────────────────────────────────────
        visitorPass(resident1.getId(), "Alice Guest", VisitorStatus.APPROVED, now, now.plus(1, ChronoUnit.DAYS));
        visitorPass(resident1.getId(), "Bob Builder", VisitorStatus.USED, now.minus(1, ChronoUnit.DAYS), now);
        visitorPass(resident2.getId(), "Courier Agent", VisitorStatus.PENDING, now.plus(1, ChronoUnit.HOURS), now.plus(3, ChronoUnit.HOURS));
        visitorPass(resident3.getId(), "Family Friend", VisitorStatus.APPROVED, now, now.plus(2, ChronoUnit.DAYS));
        visitorPass(resident4.getId(), "Plumber Mr. Raju", VisitorStatus.EXPIRED, now.minus(3, ChronoUnit.DAYS), now.minus(2, ChronoUnit.DAYS));

        // ── Parcels ────────────────────────────────────────────────────────
        Parcel parcel1 = parcel(resident1.getId(), "Amazon", "AMZ-999888", ParcelStatus.RECEIVED);
        Parcel parcel2 = parcel(resident1.getId(), "Flipkart", "FLK-112233", ParcelStatus.READY_FOR_COLLECTION);
        Parcel parcel3 = parcel(resident2.getId(), "Meesho", "MSH-556677", ParcelStatus.COLLECTED);
        Parcel parcel4 = parcel(resident3.getId(), "Amazon", "AMZ-445566", ParcelStatus.RECEIVED);
        parcelEvent(parcel1, security.getId());
        parcelEvent(parcel2, security.getId());
        parcelEvent(parcel3, resident2.getId());
        parcelEvent(parcel4, security.getId());

        // ── Complaints ─────────────────────────────────────────────────────
        complaint(resident1.getId(), "PLUMBING", "Leaking tap in the kitchen. Water is dripping constantly.", ComplaintStatus.OPEN);
        complaint(resident2.getId(), "ELECTRICAL", "Street light near Block B is not working for the past 3 days.", ComplaintStatus.ASSIGNED);
        complaint(resident3.getId(), "SECURITY", "Main gate CCTV camera seems to be malfunctioning.", ComplaintStatus.IN_PROGRESS);
        complaint(resident1.getId(), "GENERAL", "Garbage not being collected on time from Block A.", ComplaintStatus.RESOLVED);
        complaint(resident4.getId(), "PLUMBING", "Water heater in common bathroom is broken.", ComplaintStatus.OPEN);

        // ── Bulk Purchases ─────────────────────────────────────────────────
        BulkPurchase bp1 = bulkPurchase(communityAdmin.getId(), "Organic Mangoes", "FOOD",
                new BigDecimal("80.000"), new BigDecimal("120.000"), "kg",
                now.plus(30, ChronoUnit.DAYS), BulkPurchaseStatus.OPEN);
        BulkPurchase bp2 = bulkPurchase(communityAdmin.getId(), "Water Purifier Filters", "HOME",
                new BigDecimal("350.000"), new BigDecimal("500.000"), "piece",
                now.plus(45, ChronoUnit.DAYS), BulkPurchaseStatus.OPEN);
        bulkParticipation(bp1, resident1.getId(), new BigDecimal("5.000"), new BigDecimal("400.00"));
        bulkParticipation(bp1, resident2.getId(), new BigDecimal("3.000"), new BigDecimal("240.00"));
        bulkParticipation(bp1, resident3.getId(), new BigDecimal("10.000"), new BigDecimal("800.00"));
        bulkParticipation(bp2, resident1.getId(), new BigDecimal("2.000"), new BigDecimal("700.00"));

        // ── Community Events ───────────────────────────────────────────────
        CommunityEvent event1 = communityEvent(communityAdmin.getId(), "New Year Party",
                "Grand community gathering to celebrate the New Year with food, music and fun activities.",
                now.plus(60, ChronoUnit.DAYS), now.plus(60, ChronoUnit.DAYS).plus(6, ChronoUnit.HOURS),
                new BigDecimal("25000.00"), EventStatus.PUBLISHED);
        CommunityEvent event2 = communityEvent(communityAdmin.getId(), "Kids Day Carnival",
                "Fun carnival for kids with games, magic show, and prizes.",
                now.plus(30, ChronoUnit.DAYS), now.plus(30, ChronoUnit.DAYS).plus(4, ChronoUnit.HOURS),
                new BigDecimal("15000.00"), EventStatus.PUBLISHED);
        CommunityEvent event3 = communityEvent(communityAdmin.getId(), "Yoga Camp",
                "Weekend yoga and wellness camp. Open to all residents.",
                now.plus(14, ChronoUnit.DAYS), now.plus(14, ChronoUnit.DAYS).plus(2, ChronoUnit.HOURS),
                new BigDecimal("5000.00"), EventStatus.PUBLISHED);

        eventContribution(event1, resident1.getId(), new BigDecimal("1000.00"));
        eventContribution(event1, resident2.getId(), new BigDecimal("500.00"));
        eventContribution(event1, resident3.getId(), new BigDecimal("2000.00"));
        eventExpense(event1, communityAdmin.getId(), "Sound System Booking", new BigDecimal("5000.00"));
        eventExpense(event1, communityAdmin.getId(), "Catering Advance", new BigDecimal("8000.00"));

        eventParticipation(event1, resident1.getId(), EventParticipationType.ATTENDANCE);
        eventParticipation(event1, resident2.getId(), EventParticipationType.ATTENDANCE);
        eventParticipation(event1, resident3.getId(), EventParticipationType.VOLUNTEER);
        eventParticipation(event2, resident1.getId(), EventParticipationType.ATTENDANCE);
        eventParticipation(event3, resident4.getId(), EventParticipationType.ATTENDANCE);

        // ── Marketplace Listings ───────────────────────────────────────────
        listing(resident1.getId(), "Used Mountain Bike", "Good condition mountain bike, 2 years old, minimal wear.", "SPORTS", new BigDecimal("3000.00"), ListingStatus.PUBLISHED);
        listing(resident2.getId(), "Sofa Set - 5 Seater", "Premium teak wood sofa with cushions. Moving out sale.", "FURNITURE", new BigDecimal("15000.00"), ListingStatus.PUBLISHED);
        listing(resident3.getId(), "Study Table", "Wooden study table with drawers.", "FURNITURE", new BigDecimal("2500.00"), ListingStatus.PENDING_REVIEW);
        listing(resident4.getId(), "Kids Bicycle", "Small bicycle for 5-8 years old. Excellent condition.", "SPORTS", new BigDecimal("1200.00"), ListingStatus.PUBLISHED);

        // ── Vendor Profiles ────────────────────────────────────────────────
        vendor(resident1.getId(), "Fresh Bakes", "FOOD", "9876543210", true);
        vendor(resident2.getId(), "Meera's Mehendi Art", "SERVICES", "9876543211", true);
        vendor(communityAdmin.getId(), "Quick Plumbers", "PLUMBING", "9876543212", true);

        // ── Community Polls ────────────────────────────────────────────────
        CommunityPoll poll1 = poll(communityAdmin.getId(), "Which color to paint the clubhouse?", false, false, PollStatus.OPEN, now.plus(7, ChronoUnit.DAYS));
        CommunityPoll poll2 = poll(communityAdmin.getId(), "Best day for weekly community cleanup?", false, false, PollStatus.OPEN, now.plus(14, ChronoUnit.DAYS));
        CommunityPoll poll3 = poll(communityAdmin.getId(), "Should we install EV charging stations?", false, false, PollStatus.OPEN, now.plus(21, ChronoUnit.DAYS));

        PollOption o1 = pollOption(poll1, "White", 1);
        PollOption o2 = pollOption(poll1, "Beige", 2);
        PollOption o3 = pollOption(poll1, "Sky Blue", 3);
        PollOption o4 = pollOption(poll1, "Light Green", 4);

        pollOption(poll2, "Saturday Morning", 1);
        pollOption(poll2, "Sunday Morning", 2);
        pollOption(poll2, "Saturday Evening", 3);

        pollOption(poll3, "Yes, definitely", 1);
        pollOption(poll3, "No, not needed", 2);
        pollOption(poll3, "Maybe later", 3);

        // ── Reward Catalog ─────────────────────────────────────────────────
        rewardCatalog("Free Gym Pass (1 month)", 500);
        rewardCatalog("Swimming Pool Pass", 300);
        rewardCatalog("Clubhouse Booking Discount", 1000);
        rewardCatalog("Free Car Wash", 200);
        rewardCatalog("Community Store ₹100 Voucher", 150);

        // ── Reward Point Ledger ────────────────────────────────────────────
        rewardEarn(resident1.getId(), 100, "EVENT", "event-attendance-1", "Attended New Year Party planning");
        rewardEarn(resident1.getId(), 50, "POLL", "poll-vote-1", "Voted in clubhouse color poll");
        rewardEarn(resident2.getId(), 100, "EVENT", "event-attendance-2", "Attended community cleanup");
        rewardEarn(resident3.getId(), 200, "VOLUNTEER", "volunteer-1", "Volunteered for New Year Party");
        rewardEarn(resident4.getId(), 75, "COMPLAINT", "complaint-resolve-1", "Complaint resolved quickly");

        log.info("Seeded: {} users, {} notices, {} bills, {} complaints, {} events, {} polls, {} listings",
                userRepo.count(), noticeRepo.count(), billRepo.count(),
                complaintRepo.count(), eventRepo.count(), pollRepo.count(), listingRepo.count());
    }

    // ── Helper methods ─────────────────────────────────────────────────────

    private UserAccount user(String name, String email, String phone, UUID villaId, String hash, UserRole role) {
        UserAccount u = new UserAccount();
        u.setTenantId(TENANT_ID);
        u.setFullName(name);
        u.setEmail(email);
        u.setPhoneNumber(phone);
        u.setVillaId(villaId);
        u.setPasswordHash(hash);
        u.setRole(role);
        u.setEnabled(true);
        return userRepo.save(u);
    }

    private void notice(String title, String message, NoticeCategory category, UUID createdBy) {
        Notice n = new Notice();
        n.setTenantId(TENANT_ID);
        n.setTitle(title);
        n.setMessage(message);
        n.setCategory(category);
        n.setPublished(true);
        n.setCreatedBy(createdBy);
        n.setCreatedAt(Instant.now());
        noticeRepo.save(n);
    }

    private void notification(UUID userId, String title, String message) {
        Notification n = new Notification();
        n.setTenantId(TENANT_ID);
        n.setUserId(userId);
        n.setTitle(title);
        n.setMessage(message);
        n.setCreatedAt(Instant.now());
        notificationRepo.save(n);
    }

    private void bill(UUID residentId, String period, BigDecimal amount, BigDecimal water, BigDecimal electricity, BigDecimal penalty, LocalDate dueDate, PaymentStatus status) {
        MaintenanceBill b = new MaintenanceBill();
        b.setTenantId(TENANT_ID);
        b.setVillaId(TENANT_ID); // placeholder villa
        b.setResidentId(residentId);
        b.setBillingPeriod(period);
        b.setAmount(amount);
        b.setWaterCharge(water);
        b.setElectricityCharge(electricity);
        b.setPenalty(penalty);
        b.setDueDate(dueDate);
        b.setStatus(status);
        billRepo.save(b);
    }

    private PaymentTransaction payment(UUID userId, BigDecimal amount, String idemKey, String provRef, PaymentStatus status) {
        PaymentTransaction p = new PaymentTransaction();
        p.setTenantId(TENANT_ID);
        p.setUserId(userId);
        p.setAmount(amount);
        p.setIdempotencyKey(idemKey);
        p.setProviderReference(provRef);
        p.setStatus(status);
        p.setCreatedAt(Instant.now());
        if (status == PaymentStatus.SUCCESS) {
            p.setReceiptNumber("RCPT-" + UUID.randomUUID().toString().substring(0, 8));
            p.setCallbackProcessedAt(Instant.now());
        }
        return paymentRepo.save(p);
    }

    private void contribution(UUID createdBy, String title, BigDecimal amount, LocalDate dueDate, PaymentStatus status) {
        Contribution c = new Contribution();
        c.setTenantId(TENANT_ID);
        c.setCreatedBy(createdBy);
        c.setTitle(title);
        c.setAmount(amount);
        c.setDueDate(dueDate);
        c.setStatus(status);
        c.setCreatedAt(Instant.now());
        contributionRepo.save(c);
    }

    private void visitorPass(UUID residentId, String visitorName, VisitorStatus status, Instant validFrom, Instant validUntil) {
        VisitorPass v = new VisitorPass();
        v.setTenantId(TENANT_ID);
        v.setResidentId(residentId);
        v.setVisitorName(visitorName);
        v.setValidFrom(validFrom);
        v.setValidUntil(validUntil);
        v.setQrToken(UUID.randomUUID().toString());
        v.setStatus(status);
        v.setCreatedAt(Instant.now());
        if (status == VisitorStatus.APPROVED || status == VisitorStatus.USED) {
            v.setApprovedAt(Instant.now());
        }
        if (status == VisitorStatus.USED) {
            v.setUsedAt(Instant.now());
        }
        visitorRepo.save(v);
    }

    private Parcel parcel(UUID residentId, String courier, String tracking, ParcelStatus status) {
        Parcel p = new Parcel();
        p.setTenantId(TENANT_ID);
        p.setResidentId(residentId);
        p.setCourierName(courier);
        p.setTrackingReference(tracking);
        p.setStatus(status);
        p.setReceivedAt(Instant.now());
        if (status == ParcelStatus.COLLECTED) {
            p.setCollectedAt(Instant.now());
        }
        return parcelRepo.save(p);
    }

    private void parcelEvent(Parcel parcel, UUID changedBy) {
        ParcelStatusEvent e = new ParcelStatusEvent();
        e.setTenantId(TENANT_ID);
        e.setParcelId(parcel.getId());
        e.setStatus(parcel.getStatus());
        e.setChangedBy(changedBy);
        e.setChangedAt(Instant.now());
        parcelEventRepo.save(e);
    }

    private void complaint(UUID createdBy, String category, String description, ComplaintStatus status) {
        Complaint c = new Complaint();
        c.setTenantId(TENANT_ID);
        c.setTicketNumber("CMP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        c.setCreatedBy(createdBy);
        c.setCategory(category);
        c.setDescription(description);
        c.setStatus(status);
        c.setSlaDueAt(Instant.now().plus(72, ChronoUnit.HOURS));
        c.setCreatedAt(Instant.now());
        c.setUpdatedAt(Instant.now());
        complaintRepo.save(c);
    }

    private BulkPurchase bulkPurchase(UUID createdBy, String title, String category, BigDecimal unitPrice, BigDecimal marketPrice, String unitName, Instant deadline, BulkPurchaseStatus status) {
        BulkPurchase b = new BulkPurchase();
        b.setTenantId(TENANT_ID);
        b.setCreatedBy(createdBy);
        b.setTitle(title);
        b.setCategory(category);
        b.setUnitPrice(unitPrice);
        b.setMarketUnitPrice(marketPrice);
        b.setUnitName(unitName);
        b.setDeadline(deadline);
        b.setStatus(status);
        b.setCreatedAt(Instant.now());
        return bulkRepo.save(b);
    }

    private void bulkParticipation(BulkPurchase purchase, UUID residentId, BigDecimal quantity, BigDecimal amount) {
        BulkPurchaseParticipation p = new BulkPurchaseParticipation();
        p.setTenantId(TENANT_ID);
        p.setPurchaseId(purchase.getId());
        p.setResidentId(residentId);
        p.setQuantity(quantity);
        p.setAmount(amount);
        p.setCreatedAt(Instant.now());
        bulkParticipationRepo.save(p);
    }

    private CommunityEvent communityEvent(UUID createdBy, String title, String description, Instant starts, Instant ends, BigDecimal budget, EventStatus status) {
        CommunityEvent e = new CommunityEvent();
        e.setTenantId(TENANT_ID);
        e.setCreatedBy(createdBy);
        e.setTitle(title);
        e.setDescription(description);
        e.setStartsAt(starts);
        e.setEndsAt(ends);
        e.setBudget(budget);
        e.setStatus(status);
        e.setCreatedAt(Instant.now());
        return eventRepo.save(e);
    }

    private void eventContribution(CommunityEvent event, UUID residentId, BigDecimal amount) {
        EventContribution c = new EventContribution();
        c.setTenantId(TENANT_ID);
        c.setEventId(event.getId());
        c.setResidentId(residentId);
        c.setAmount(amount);
        c.setCreatedAt(Instant.now());
        eventContributionRepo.save(c);
    }

    private void eventExpense(CommunityEvent event, UUID recordedBy, String description, BigDecimal amount) {
        EventExpense x = new EventExpense();
        x.setTenantId(TENANT_ID);
        x.setEventId(event.getId());
        x.setRecordedBy(recordedBy);
        x.setDescription(description);
        x.setAmount(amount);
        x.setCreatedAt(Instant.now());
        eventExpenseRepo.save(x);
    }

    private void eventParticipation(CommunityEvent event, UUID residentId, EventParticipationType type) {
        EventParticipation p = new EventParticipation();
        p.setTenantId(TENANT_ID);
        p.setEventId(event.getId());
        p.setResidentId(residentId);
        p.setType(type);
        p.setCreatedAt(Instant.now());
        eventParticipationRepo.save(p);
    }

    private void listing(UUID sellerId, String title, String description, String category, BigDecimal price, ListingStatus status) {
        MarketplaceListing l = new MarketplaceListing();
        l.setTenantId(TENANT_ID);
        l.setSellerId(sellerId);
        l.setTitle(title);
        l.setDescription(description);
        l.setCategory(category);
        l.setPrice(price);
        l.setStatus(status);
        l.setCreatedAt(Instant.now());
        listingRepo.save(l);
    }

    private void vendor(UUID ownerId, String name, String category, String contact, boolean approved) {
        VendorProfile v = new VendorProfile();
        v.setTenantId(TENANT_ID);
        v.setOwnerId(ownerId);
        v.setName(name);
        v.setCategory(category);
        v.setContact(contact);
        v.setApproved(approved);
        v.setCreatedAt(Instant.now());
        vendorRepo.save(v);
    }

    private CommunityPoll poll(UUID createdBy, String question, boolean anonymous, boolean multiple, PollStatus status, Instant closesAt) {
        CommunityPoll p = new CommunityPoll();
        p.setTenantId(TENANT_ID);
        p.setCreatedBy(createdBy);
        p.setQuestion(question);
        p.setAnonymousVoting(anonymous);
        p.setMultipleChoice(multiple);
        p.setStatus(status);
        p.setClosesAt(closesAt);
        p.setCreatedAt(Instant.now());
        return pollRepo.save(p);
    }

    private PollOption pollOption(CommunityPoll poll, String label, int order) {
        PollOption o = new PollOption();
        o.setTenantId(TENANT_ID);
        o.setPollId(poll.getId());
        o.setLabel(label);
        o.setDisplayOrder(order);
        return pollOptionRepo.save(o);
    }

    private void rewardCatalog(String name, int pointsCost) {
        RewardCatalogItem r = new RewardCatalogItem();
        r.setTenantId(TENANT_ID);
        r.setName(name);
        r.setPointsCost(pointsCost);
        r.setActive(true);
        rewardCatalogRepo.save(r);
    }

    private void rewardEarn(UUID userId, int points, String sourceType, String sourceKey, String description) {
        RewardPointLedger l = new RewardPointLedger();
        l.setTenantId(TENANT_ID);
        l.setUserId(userId);
        l.setType(RewardEntryType.EARN);
        l.setPoints(points);
        l.setSourceType(sourceType);
        l.setSourceKey(sourceType + ":" + sourceKey);
        l.setIdempotencyKey("earn:" + sourceType + ":" + sourceKey);
        l.setDescription(description);
        l.setCreatedAt(Instant.now());
        rewardLedgerRepo.save(l);
    }
}
