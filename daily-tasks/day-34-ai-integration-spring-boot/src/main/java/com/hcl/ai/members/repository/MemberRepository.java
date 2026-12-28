package com.hcl.ai.members.repository;

import com.hcl.ai.members.model.MemberEntity;
import com.hcl.ai.members.model.MemberStatus;
import com.hcl.ai.members.model.MemberTier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface MemberRepository extends JpaRepository<MemberEntity, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByMemberCodeIgnoreCase(String memberCode);

    Optional<MemberEntity> findByEmailIgnoreCase(String email);

    @Query("""
            SELECT m FROM MemberEntity m
            WHERE (:tier IS NULL OR m.tier = :tier)
              AND (:status IS NULL OR m.status = :status)
            """)
    Page<MemberEntity> searchMembers(
            @Param("tier") MemberTier tier,
            @Param("status") MemberStatus status,
            Pageable pageable);
}
