package com.praveen.community.marketplace.dto;
import com.praveen.community.marketplace.entity.ListingStatus;
import lombok.AllArgsConstructor; import lombok.Getter; import java.math.BigDecimal; import java.time.Instant; import java.util.UUID;
@Getter @AllArgsConstructor public class ListingResponse { private UUID id; private UUID sellerId; private String title; private String description; private String category; private BigDecimal price; private ListingStatus status; private Instant createdAt; }
