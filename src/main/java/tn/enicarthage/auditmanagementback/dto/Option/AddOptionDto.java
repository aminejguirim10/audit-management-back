package tn.enicarthage.auditmanagementback.dto.Option;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddOptionDto(@NotBlank(message ="Label est requise!")
                           String label
                           ) {
}
