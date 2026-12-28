package com.hcl.ai.members.dto;

import com.hcl.ai.members.model.MemberStatus;
import com.hcl.ai.members.model.MemberTier;

public record MemberResponse(
        Long id,
        String memberCode,
        String fullName,
        String email,
        MemberTier tier,
        MemberStatus status
) {
}
