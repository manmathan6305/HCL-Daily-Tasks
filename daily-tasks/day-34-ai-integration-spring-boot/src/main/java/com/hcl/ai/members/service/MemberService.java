package com.hcl.ai.members.service;

import com.hcl.ai.common.DuplicateResourceException;
import com.hcl.ai.common.ResourceNotFoundException;
import com.hcl.ai.members.dto.CreateMemberRequest;
import com.hcl.ai.members.dto.MemberResponse;
import com.hcl.ai.members.dto.UpdateMemberRequest;
import com.hcl.ai.members.model.MemberEntity;
import com.hcl.ai.members.model.MemberStatus;
import com.hcl.ai.members.model.MemberTier;
import com.hcl.ai.members.repository.MemberRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class MemberService {

    private final MemberRepository repository;

    public MemberService(MemberRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public Page<MemberResponse> listPaged(MemberTier tier, MemberStatus status, Pageable pageable) {
        return repository.searchMembers(tier, status, pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public MemberResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public MemberResponse create(CreateMemberRequest request) {
        String code = request.memberCode().trim().toUpperCase();
        String email = request.email().trim().toLowerCase();
        if (repository.existsByMemberCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Member code already exists: " + code);
        }
        if (repository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Email already registered: " + email);
        }
        MemberEntity saved = repository.save(new MemberEntity(
                code,
                request.fullName().trim(),
                email,
                request.tier(),
                MemberStatus.ACTIVE,
                "Created via API",
                Instant.now()
        ));
        return toResponse(saved);
    }

    @Transactional
    public MemberResponse update(Long id, UpdateMemberRequest request) {
        MemberEntity existing = findOrThrow(id);
        String email = request.email().trim().toLowerCase();
        repository.findByEmailIgnoreCase(email).ifPresent(other -> {
            if (!other.getId().equals(id)) {
                throw new DuplicateResourceException("Email belongs to another member: " + email);
            }
        });
        existing.setFullName(request.fullName().trim());
        existing.setEmail(email);
        existing.setTier(request.tier());
        existing.setStatus(request.status());
        return toResponse(repository.save(existing));
    }

    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Member not found with id=" + id);
        }
        repository.deleteById(id);
    }

    private MemberEntity findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id=" + id));
    }

    private MemberResponse toResponse(MemberEntity m) {
        return new MemberResponse(m.getId(), m.getMemberCode(), m.getFullName(), m.getEmail(), m.getTier(), m.getStatus());
    }
}
