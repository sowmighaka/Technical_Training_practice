package com.example.queueless.repository;

import com.example.queueless.entity.Branch;
import com.example.queueless.entity.Organisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BranchRepository extends JpaRepository<Branch, Long> {

    List<Branch> findByOrganisation(Organisation organisation);

    List<Branch> findByOrganisationAndActiveTrue(Organisation organisation);

    // Tenant-safe lookup: only returns a branch if it belongs to the given org
    Optional<Branch> findByIdAndOrganisation(Long id, Organisation organisation);
}
