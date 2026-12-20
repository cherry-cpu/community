package com.praveen.community.carpool.repository;
import com.praveen.community.carpool.entity.CarPoolPassenger; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface CarPoolPassengerRepository extends JpaRepository<CarPoolPassenger,UUID>{Optional<CarPoolPassenger> findByTenantIdAndRideIdAndPassengerId(UUID tenantId,UUID rideId,UUID passengerId); long countByTenantIdAndRideId(UUID tenantId,UUID rideId);}
