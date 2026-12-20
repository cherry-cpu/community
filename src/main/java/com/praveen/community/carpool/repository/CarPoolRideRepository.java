package com.praveen.community.carpool.repository;
import com.praveen.community.carpool.entity.*;
import com.praveen.community.carpool.entity.CarPoolRide;
import com.praveen.community.carpool.entity.RideStatus;
import org.springframework.data.jpa.repository.*; import jakarta.persistence.LockModeType; import java.util.*;
public interface CarPoolRideRepository extends JpaRepository<CarPoolRide,UUID>{List<CarPoolRide> findByTenantIdAndStatusAndDepartureAtAfterOrderByDepartureAtAsc(UUID tenantId, RideStatus status, java.time.Instant after); @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<CarPoolRide> findLockedById(UUID id);}
