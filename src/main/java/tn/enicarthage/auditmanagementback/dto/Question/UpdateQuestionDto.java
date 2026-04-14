package tn.enicarthage.auditmanagementback.dto.Question;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.TypeQuestion;

public record UpdateQuestionDto(@NotNull
                                Long questionId,
                                @NotBlank
                                String title,
                                @NotNull
                                 TypeQuestion type) {
}
