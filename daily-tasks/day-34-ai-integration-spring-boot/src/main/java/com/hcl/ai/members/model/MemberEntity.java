package com.hcl.ai.members.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "library_members")
public class MemberEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_code", nullable = false, unique = true, length = 20)
    private String memberCode;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 120)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, length = 20)
    private MemberTier tier;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private MemberStatus status;

    @Column(name = "internal_notes", length = 255)
    private String internalNotes;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected MemberEntity() {
    }

    public MemberEntity(
            String memberCode, String fullName, String email,
            MemberTier tier, MemberStatus status, String internalNotes, Instant createdAt) {
        this.memberCode = memberCode;
        this.fullName = fullName;
        this.email = email;
        this.tier = tier;
        this.status = status;
        this.internalNotes = internalNotes;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getMemberCode() { return memberCode; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public MemberTier getTier() { return tier; }
    public void setTier(MemberTier tier) { this.tier = tier; }
    public MemberStatus getStatus() { return status; }
    public void setStatus(MemberStatus status) { this.status = status; }
    public String getInternalNotes() { return internalNotes; }
    public Instant getCreatedAt() { return createdAt; }
}
