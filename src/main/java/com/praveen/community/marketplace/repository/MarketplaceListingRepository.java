package com.praveen.community.marketplace.repository;
import com.praveen.community.marketplace.entity.*;
import com.praveen.community.marketplace.entity.ListingStatus;
import com.praveen.community.marketplace.entity.MarketplaceListing;
import org.springframework.data.jpa.repository.JpaRepository; import java.util.List; import java.util.UUID;
public interface MarketplaceListingRepository extends JpaRepository<MarketplaceListing,UUID>{List<MarketplaceListing> findByTenantIdAndStatusAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(UUID t, ListingStatus s, String q);List<MarketplaceListing> findByTenantIdAndSellerIdOrderByCreatedAtDesc(UUID t, UUID s);}
