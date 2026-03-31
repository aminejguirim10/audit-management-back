package tn.enicarthage.auditmanagementback.dto.Question;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.dto.Option.AddOptionDto;
import tn.enicarthage.auditmanagementback.model.TypeQuestion;

import java.util.List;

public record AddQuestionDto(@NotBlank(message ="Titre est requis!")
                              String title,
                             @NotNull(message ="Type Question est requis!")
                             TypeQuestion type,
                             List<AddOptionDto> options) {
}
