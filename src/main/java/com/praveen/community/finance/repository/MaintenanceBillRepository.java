package com.praveen.community.finance.repository;
import com.praveen.community.finance.entity.MaintenanceBill; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List; import java.util.UUID;
public interface MaintenanceBillRepository extends JpaRepository<MaintenanceBill, UUID> {
    List<MaintenanceBill> findByTenantIdAndResidentIdOrderByDueDateDesc(UUID tenantId, UUID residentId);
    List<MaintenanceBill> findByTenantIdAndDueDateBetween(UUID tenantId, java.time.LocalDate from, java.time.LocalDate to);
}
