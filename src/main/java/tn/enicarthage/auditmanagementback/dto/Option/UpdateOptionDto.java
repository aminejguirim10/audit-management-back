package tn.enicarthage.auditmanagementback.dto.Option;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record UpdateOptionDto(
        @NotNull
        Long optionId,
        @NotBlank
        String label) {
}
