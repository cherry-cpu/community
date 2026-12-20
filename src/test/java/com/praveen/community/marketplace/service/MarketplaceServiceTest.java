package com.praveen.community.marketplace.service;
import com.praveen.community.marketplace.dto.ListingRequest;
import com.praveen.community.marketplace.dto.ListingResponse;
import com.praveen.community.marketplace.entity.ListingStatus;
import com.praveen.community.marketplace.entity.MarketplaceListing;
import com.praveen.community.marketplace.entity.MarketplaceWishlist;
import com.praveen.community.marketplace.repository.MarketplaceListingRepository;
import com.praveen.community.marketplace.repository.MarketplaceWishlistRepository;
import com.praveen.community.marketplace.repository.VendorProfileRepository;
import com.praveen.community.tenant.TenantContext;
import org.junit.jupiter.api.*; import org.junit.jupiter.api.extension.ExtendWith; import org.mockito.Mock; import org.mockito.junit.jupiter.MockitoExtension; import java.math.BigDecimal; import java.util.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any; import static org.mockito.Mockito.*;
@ExtendWith(MockitoExtension.class) class MarketplaceServiceTest {
 @Mock
 MarketplaceListingRepository listings; @Mock
    VendorProfileRepository vendors; @Mock
    MarketplaceWishlistRepository wishlist;
 @AfterEach void clear(){
     TenantContext.clear();}
 @Test void newListingIsHiddenUntilModerated(){UUID t=UUID.randomUUID();TenantContext.setTenantId(t);when(listings.save(any())).thenAnswer(i->i.getArgument(0));
     ListingRequest r=new ListingRequest();r.setTitle("Table");r.setDescription("Used table");r.setCategory("Furniture");r.setPrice(new BigDecimal("100.00"));
     ListingResponse out=new MarketplaceService(listings,vendors,wishlist).createListing(UUID.randomUUID(),r);assertEquals(ListingStatus.PENDING_REVIEW,out.getStatus());}
 @Test void wishlistIsIdempotent(){UUID t=UUID.randomUUID(),id=UUID.randomUUID(),u=UUID.randomUUID();TenantContext.setTenantId(t);
     MarketplaceListing l=new MarketplaceListing();l.setId(id);l.setTenantId(t);l.setStatus(ListingStatus.PUBLISHED);when(listings.findById(id)).thenReturn(Optional.of(l));when(wishlist.findByTenantIdAndListingIdAndUserId(t,id,u)).thenReturn(Optional.of(new MarketplaceWishlist()));new MarketplaceService(listings,vendors,wishlist).wishlist(u,id);verify(wishlist,never()).save(any());}
}
