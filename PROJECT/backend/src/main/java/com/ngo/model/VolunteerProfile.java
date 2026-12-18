package com.ngo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "volunteer_profiles")
public class VolunteerProfile extends BaseEntity {

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;

    @Column(name = "skills_summary", length = 500)
    private String skillsSummary;

    @Column(length = 500)
    private String interests;

    @Column(length = 500)
    private String availability;

    @Enumerated(EnumType.STRING)
    @Column(name = "approval_status", nullable = false, length = 30)
    private VolunteerApplicationStatus approvalStatus;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @ManyToMany
    @JoinTable(
        name = "volunteer_skills",
        joinColumns = @JoinColumn(name = "volunteer_profile_id"),
        inverseJoinColumns = @JoinColumn(name = "skill_id"),
        uniqueConstraints = @UniqueConstraint(
            name = "uk_volunteer_skills",
            columnNames = {"volunteer_profile_id", "skill_id"}
        )
    )
    private Set<Skill> skills = new HashSet<>();

    protected VolunteerProfile() {
    }

    public VolunteerProfile(
        User user,
        String skillsSummary,
        String interests,
        String availability,
        VolunteerApplicationStatus approvalStatus
    ) {
        this.user = user;
        this.skillsSummary = skillsSummary;
        this.interests = interests;
        this.availability = availability;
        this.approvalStatus = approvalStatus;
    }

    public User getUser() {
        return user;
    }

    public String getSkillsSummary() {
        return skillsSummary;
    }

    public void setSkillsSummary(String skillsSummary) {
        this.skillsSummary = skillsSummary;
    }

    public String getInterests() {
        return interests;
    }

    public void setInterests(String interests) {
        this.interests = interests;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public VolunteerApplicationStatus getApprovalStatus() {
        return approvalStatus;
    }

    public void setApprovalStatus(VolunteerApplicationStatus approvalStatus) {
        this.approvalStatus = approvalStatus;
    }

    public LocalDateTime getApprovedAt() {
        return approvedAt;
    }

    public void setApprovedAt(LocalDateTime approvedAt) {
        this.approvedAt = approvedAt;
    }

    public User getApprovedBy() {
        return approvedBy;
    }

    public void setApprovedBy(User approvedBy) {
        this.approvedBy = approvedBy;
    }

    public Set<Skill> getSkills() {
        return skills;
    }

    public void replaceSkills(Set<Skill> replacementSkills) {
        this.skills.clear();
        this.skills.addAll(replacementSkills);
    }

}
