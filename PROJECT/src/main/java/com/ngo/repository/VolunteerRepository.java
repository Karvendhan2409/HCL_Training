package com.ngo.repository;

import com.ngo.model.VolunteerProfile;
import com.ngo.model.VolunteerApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VolunteerRepository extends JpaRepository<VolunteerProfile, Long> {

    @EntityGraph(attributePaths = {"user", "skills", "approvedBy"})
    Optional<VolunteerProfile> findByUserEmail(String email);

    boolean existsByUserEmail(String email);

    @Override
    @EntityGraph(attributePaths = {"user", "skills", "approvedBy"})
    Optional<VolunteerProfile> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"user", "skills", "approvedBy"})
    Page<VolunteerProfile> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"user", "skills", "approvedBy"})
    Page<VolunteerProfile> findAllByApprovalStatus(
        VolunteerApplicationStatus approvalStatus,
        Pageable pageable
    );

    long countByApprovalStatus(VolunteerApplicationStatus approvalStatus);
}
