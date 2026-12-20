package com.praveen.community.marketplace.service;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.marketplace.dto.*; import com.praveen.community.marketplace.entity.*; import com.praveen.community.marketplace.repository.*;
import com.praveen.community.marketplace.dto.ListingRequest;
import com.praveen.community.marketplace.dto.ListingResponse;
import com.praveen.community.marketplace.dto.VendorRequest;
import com.praveen.community.marketplace.entity.ListingStatus;
import com.praveen.community.marketplace.entity.MarketplaceListing;
import com.praveen.community.marketplace.entity.MarketplaceWishlist;
import com.praveen.community.marketplace.entity.VendorProfile;
import com.praveen.community.tenant.TenantContext;
import com.praveen.community.marketplace.repository.MarketplaceListingRepository;
import com.praveen.community.marketplace.repository.MarketplaceWishlistRepository;
import com.praveen.community.marketplace.repository.VendorProfileRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.Instant; import java.util.*; import java.util.stream.Collectors;
@Service @RequiredArgsConstructor public class MarketplaceService {
 private final MarketplaceListingRepository listings; private final VendorProfileRepository vendors; private final MarketplaceWishlistRepository wishlist;
 @Transactional public ListingResponse createListing(UUID user, ListingRequest r){
     MarketplaceListing l=new MarketplaceListing();l.setTenantId(TenantContext.requireTenantId());l.setSellerId(user);l.setTitle(r.getTitle());l.setDescription(r.getDescription());l.setCategory(r.getCategory());l.setPrice(r.getPrice().setScale(2));l.setStatus(ListingStatus.PENDING_REVIEW);l.setCreatedAt(Instant.now());return out(listings.save(l));}
 public List<ListingResponse> search(String query){String q=query==null?"":query;return listings.findByTenantIdAndStatusAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(TenantContext.requireTenantId(),ListingStatus.PUBLISHED,q).stream().map(this::out).collect(Collectors.toList());}
 public List<ListingResponse> myListings(UUID user){return listings.findByTenantIdAndSellerIdOrderByCreatedAtDesc(TenantContext.requireTenantId(),user).stream().map(this::out).collect(Collectors.toList());}
 public List<ListingResponse> pendingListings(){return listings.findByTenantIdAndStatusAndTitleContainingIgnoreCaseOrderByCreatedAtDesc(TenantContext.requireTenantId(),ListingStatus.PENDING_REVIEW,"").stream().map(this::out).collect(Collectors.toList());}
 @Transactional public ListingResponse moderate(UUID id,ListingStatus status){MarketplaceListing l=owned(id);if(status!=ListingStatus.PUBLISHED&&status!=ListingStatus.REJECTED)throw new IllegalArgumentException("Listings may only be published or rejected");l.setStatus(status);return out(listings.save(l));}
 @Transactional public void wishlist(UUID user,UUID id){MarketplaceListing l=owned(id);if(l.getStatus()!=ListingStatus.PUBLISHED)throw new IllegalArgumentException("Listing is not published");if(wishlist.findByTenantIdAndListingIdAndUserId(TenantContext.requireTenantId(),id,user).isPresent())return;
     MarketplaceWishlist w=new MarketplaceWishlist();w.setTenantId(l.getTenantId());w.setListingId(id);w.setUserId(user);w.setCreatedAt(Instant.now());wishlist.save(w);}
 @Transactional public VendorProfile createVendor(UUID user, VendorRequest r){VendorProfile v=new VendorProfile();v.setTenantId(TenantContext.requireTenantId());v.setOwnerId(user);v.setName(r.getName());v.setCategory(r.getCategory());v.setContact(r.getContact());v.setApproved(false);v.setCreatedAt(Instant.now());return vendors.save(v);}
 public List<VendorProfile> vendors(){return vendors.findByTenantIdAndApprovedTrueOrderByNameAsc(TenantContext.requireTenantId());}
 public List<VendorProfile> myVendors(UUID owner){return vendors.findByTenantIdAndOwnerIdOrderByNameAsc(TenantContext.requireTenantId(),owner);}
 public List<VendorProfile> pendingVendors(){return vendors.findByTenantIdAndApprovedFalseOrderByCreatedAtDesc(TenantContext.requireTenantId());}
 @Transactional public VendorProfile updateVendor(UUID actor, UUID id, VendorRequest r, boolean isAdmin){
  VendorProfile v=vendors.findById(id).filter(x->TenantContext.requireTenantId().equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));
  if(!isAdmin && !actor.equals(v.getOwnerId())) throw new SecurityException("You can only edit your own vendor profile");
  v.setName(r.getName());v.setCategory(r.getCategory());v.setContact(r.getContact());return vendors.save(v);
 }
 @Transactional public VendorProfile approveVendor(UUID id){VendorProfile v=vendors.findById(id).filter(x->TenantContext.requireTenantId().equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Vendor not found"));v.setApproved(true);return vendors.save(v);}
 private MarketplaceListing owned(UUID id){return listings.findById(id).filter(x->TenantContext.requireTenantId().equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Listing not found"));}
 private ListingResponse out(MarketplaceListing l){return new ListingResponse(l.getId(),l.getSellerId(),l.getTitle(),l.getDescription(),l.getCategory(),l.getPrice(),l.getStatus(),l.getCreatedAt());}
}
