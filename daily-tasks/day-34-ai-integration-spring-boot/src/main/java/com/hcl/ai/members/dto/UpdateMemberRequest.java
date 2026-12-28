package com.hcl.ai.members.dto;

import com.hcl.ai.members.model.MemberStatus;
import com.hcl.ai.members.model.MemberTier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateMemberRequest(
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email String email,
        @NotNull MemberTier tier,
        @NotNull MemberStatus status
) {
}
