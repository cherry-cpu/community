package com.praveen.community.marketplace.controller;
import com.praveen.community.marketplace.dto.*; import com.praveen.community.marketplace.entity.*;
import com.praveen.community.marketplace.dto.ListingRequest;
import com.praveen.community.marketplace.dto.ListingResponse;
import com.praveen.community.marketplace.dto.VendorRequest;
import com.praveen.community.marketplace.entity.ListingStatus;
import com.praveen.community.marketplace.entity.VendorProfile;
import com.praveen.community.marketplace.service.MarketplaceService; import lombok.RequiredArgsConstructor; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import jakarta.validation.Valid; import java.util.*; import java.util.List;
@RestController @RequestMapping("/api/marketplace") @RequiredArgsConstructor public class MarketplaceController {
 private final MarketplaceService service;
 @PostMapping("/listings") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public ListingResponse listing(Authentication a, @Valid @RequestBody ListingRequest r){return service.createListing(id(a),r);}
 @GetMapping("/listings") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public List<ListingResponse> search(@RequestParam(required=false) String query){return service.search(query);}
 @GetMapping("/my-listings") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public List<ListingResponse> myListings(Authentication a){return service.myListings(id(a));}
 @GetMapping("/pending") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public List<ListingResponse> pending(){return service.pendingListings();}
 @PutMapping("/listings/{id}/moderate") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public ListingResponse moderate(@PathVariable UUID id,@RequestParam ListingStatus status){return service.moderate(id,status);}
 @PutMapping("/listings/{id}/wishlist") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public void wishlist(Authentication a,@PathVariable UUID id){service.wishlist(id(a),id);}
 @PostMapping("/vendors") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public VendorProfile vendor(Authentication a, @Valid @RequestBody VendorRequest r){return service.createVendor(id(a),r);}
 @GetMapping("/vendors") @org.springframework.security.access.prepost.PreAuthorize("!hasRole('SECURITY')") public List<VendorProfile> vendors(){return service.vendors();}
 @GetMapping("/vendors/mine") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('VENDOR','SUPER_ADMIN','COMMUNITY_ADMIN')") public List<VendorProfile> myVendors(Authentication a){return service.myVendors(id(a));}
 @GetMapping("/vendors/pending") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public List<VendorProfile> pendingVendors(){return service.pendingVendors();}
 @PutMapping("/vendors/{id}") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('VENDOR','SUPER_ADMIN','COMMUNITY_ADMIN')") public VendorProfile updateVendor(Authentication a,@PathVariable UUID id,@Valid @RequestBody VendorRequest r){
  boolean isAdmin=a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_SUPER_ADMIN")||x.getAuthority().equals("ROLE_COMMUNITY_ADMIN"));
  return service.updateVendor(id(a),id,r,isAdmin);
 }
 @PutMapping("/vendors/{id}/approve") @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('SUPER_ADMIN','COMMUNITY_ADMIN')") public VendorProfile approve(@PathVariable UUID id){return service.approveVendor(id);}
 private UUID id(Authentication a){return UUID.fromString(a.getName());}
}
