package com.praveen.community.carpool.service;
import com.praveen.community.carpool.dto.CarPoolRideRequest; import com.praveen.community.carpool.entity.*; import com.praveen.community.carpool.repository.*;
import com.praveen.community.carpool.entity.CarPoolPassenger;
import com.praveen.community.carpool.entity.CarPoolRide;
import com.praveen.community.carpool.entity.RideStatus;
import com.praveen.community.exception.ResourceNotFoundException; import com.praveen.community.tenant.TenantContext;
import com.praveen.community.carpool.repository.CarPoolPassengerRepository;
import com.praveen.community.carpool.repository.CarPoolRideRepository;
import lombok.RequiredArgsConstructor; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.Transactional; import java.time.Instant; import java.util.*;
@Service @RequiredArgsConstructor public class CarPoolService {
 private final CarPoolRideRepository rides; private final CarPoolPassengerRepository passengers;
 @Transactional public CarPoolRide create(UUID driver, CarPoolRideRequest r){CarPoolRide ride=new CarPoolRide();ride.setTenantId(TenantContext.requireTenantId());ride.setDriverId(driver);ride.setOrigin(r.getOrigin());ride.setDestination(r.getDestination());ride.setDepartureAt(r.getDepartureAt());ride.setSeatCapacity(r.getSeatCapacity());ride.setSeatsAvailable(r.getSeatCapacity());ride.setStatus(RideStatus.OPEN);ride.setCreatedAt(Instant.now());return rides.save(ride);}
 public List<CarPoolRide> search(){return rides.findByTenantIdAndStatusAndDepartureAtAfterOrderByDepartureAtAsc(TenantContext.requireTenantId(),RideStatus.OPEN,Instant.now());}
 @Transactional public CarPoolRide join(UUID user,UUID rideId){UUID t=TenantContext.requireTenantId();CarPoolRide r=rides.findLockedById(rideId).filter(x->t.equals(x.getTenantId())).orElseThrow(()->new ResourceNotFoundException("Ride not found"));if(r.getDriverId().equals(user))throw new IllegalArgumentException("Driver cannot join own ride");if(passengers.findByTenantIdAndRideIdAndPassengerId(t,rideId,user).isPresent())throw new IllegalArgumentException("Already joined");if(r.getSeatsAvailable()<1||r.getStatus()!=RideStatus.OPEN)throw new IllegalArgumentException("Ride is full or unavailable");
     CarPoolPassenger p=new CarPoolPassenger();p.setTenantId(t);p.setRideId(rideId);p.setPassengerId(user);p.setJoinedAt(Instant.now());passengers.save(p);r.setSeatsAvailable(r.getSeatsAvailable()-1);if(r.getSeatsAvailable()==0)r.setStatus(RideStatus.FULL);return rides.save(r);}
}
