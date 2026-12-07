package com.example.queueless.repository;

import com.example.queueless.entity.Organisation;
import com.example.queueless.entity.User;
import com.example.queueless.enums.OrganisationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface OrganisationRepository extends JpaRepository<Organisation, Long> {

    Optional<Organisation> findBySlug(String slug);

    boolean existsBySlug(String slug);

    List<Organisation> findByOwner(User owner);

    List<Organisation> findByStatus(OrganisationStatus status);

    List<Organisation> findByStatusOrderByCreatedAtDesc(OrganisationStatus status);
}
