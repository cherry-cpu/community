package com.praveen.community.community.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

/**
 * Community (tenant) metadata allowing human-readable names and short codes instead of raw UUIDs.
 */
@Getter
@Setter
@Entity
@Table(name = "communities")
public class Community {
    @Id
    private UUID id;

    @PrePersist
    void assignIdIfMissing() {
        if (id == null) {
            id = UUID.randomUUID();
        }
    }

    @Column(name = "name", nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "code", nullable = false, unique = true, length = 80)
    private String code;

    @Column(name = "city", length = 100)
    private String city;

    @Column(name = "address", length = 300)
    private String address;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}
