package com.praveen.community.rewards.repository;
import com.praveen.community.rewards.entity.*;
import com.praveen.community.rewards.entity.RewardPointLedger;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface RewardPointLedgerRepository extends JpaRepository<RewardPointLedger,UUID> {
 Optional<RewardPointLedger> findByTenantIdAndUserIdAndSourceKey(UUID tenant,UUID user,String sourceKey);
 Optional<RewardPointLedger> findByTenantIdAndUserIdAndIdempotencyKey(UUID tenant,UUID user,String key);
 List<RewardPointLedger> findByTenantIdAndUserId(UUID tenant,UUID user);
}
