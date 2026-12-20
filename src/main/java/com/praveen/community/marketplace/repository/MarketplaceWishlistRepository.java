package com.praveen.community.marketplace.repository;
import com.praveen.community.marketplace.entity.MarketplaceWishlist; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional; import java.util.UUID;
public interface MarketplaceWishlistRepository extends JpaRepository<MarketplaceWishlist,UUID>{Optional<MarketplaceWishlist> findByTenantIdAndListingIdAndUserId(UUID t,UUID l,UUID u);}
