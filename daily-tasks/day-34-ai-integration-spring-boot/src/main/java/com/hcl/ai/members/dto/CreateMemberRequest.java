package com.hcl.ai.members.dto;

import com.hcl.ai.members.model.MemberTier;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateMemberRequest(
        @NotBlank @Pattern(regexp = "^MEM\\d{3,6}$", message = "memberCode must match MEM followed by 3-6 digits.") String memberCode,
        @NotBlank @Size(min = 2, max = 100) String fullName,
        @NotBlank @Email String email,
        @NotNull MemberTier tier
) {
}
