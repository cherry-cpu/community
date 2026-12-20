package com.praveen.community.bulk.repository;
import com.praveen.community.bulk.entity.BulkPurchaseParticipation; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.Optional; import java.util.UUID;
public interface BulkPurchaseParticipationRepository extends JpaRepository<BulkPurchaseParticipation,UUID>{Optional<BulkPurchaseParticipation> findByTenantIdAndPurchaseIdAndResidentId(UUID t,UUID p,UUID r); List<BulkPurchaseParticipation> findByTenantIdAndPurchaseId(UUID t,UUID p);}
