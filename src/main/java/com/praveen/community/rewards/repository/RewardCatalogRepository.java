package com.praveen.community.rewards.repository;
import com.praveen.community.rewards.entity.RewardCatalogItem; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface RewardCatalogRepository extends JpaRepository<RewardCatalogItem,UUID> { List<RewardCatalogItem> findByTenantIdAndActiveTrue(UUID tenantId); }
