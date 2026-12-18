package com.ngo.repository;

import com.ngo.model.VolunteerProfile;
import com.ngo.model.VolunteerApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VolunteerRepository extends JpaRepository<VolunteerProfile, Long> {

    @Query("select profile from VolunteerProfile profile where profile.user.id = :userId")
    Optional<VolunteerProfile> findByUserId(@Param("userId") Long userId);

    @Query("""
        select case when count(profile) > 0 then true else false end
        from VolunteerProfile profile where profile.user.id = :userId
        """)
    boolean existsByUserId(@Param("userId") Long userId);

    Page<VolunteerProfile> findAllByApprovalStatus(
        VolunteerApplicationStatus approvalStatus,
        Pageable pageable
    );

    long countByApprovalStatus(VolunteerApplicationStatus approvalStatus);
}
