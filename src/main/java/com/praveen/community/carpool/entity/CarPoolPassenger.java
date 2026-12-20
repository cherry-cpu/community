package com.praveen.community.carpool.entity;
import lombok.Getter; import lombok.Setter; import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
@Getter @Setter @Entity @Table(name="car_pool_passengers",uniqueConstraints=@UniqueConstraint(name="uk_car_pool_passenger",columnNames={"ride_id","passenger_id"}))
public class CarPoolPassenger { @Id @GeneratedValue(strategy=GenerationType.AUTO) private UUID id; @Column(name="tenant_id",nullable=false,updatable=false) private UUID tenantId; @Column(name="ride_id",nullable=false,updatable=false) private UUID rideId; @Column(name="passenger_id",nullable=false,updatable=false) private UUID passengerId; @Column(nullable=false) private Instant joinedAt; }
