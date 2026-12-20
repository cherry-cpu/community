package com.praveen.community.community.repository;

import com.praveen.community.community.entity.Community;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Lookup repository for communities (tenants) by ID, short code, or name.
 */
public interface CommunityRepository extends JpaRepository<Community, UUID> {
    List<Community> findByActiveTrueOrderByNameAsc();

    List<Community> findAllByOrderByNameAsc();

    Optional<Community> findByCodeIgnoreCaseAndActiveTrue(String code);

    Optional<Community> findByNameIgnoreCaseAndActiveTrue(String name);

    boolean existsByNameIgnoreCaseOrCodeIgnoreCase(String name, String code);
}

