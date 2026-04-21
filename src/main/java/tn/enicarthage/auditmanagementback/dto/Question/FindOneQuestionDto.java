package tn.enicarthage.auditmanagementback.dto.Question;

import tn.enicarthage.auditmanagementback.dto.Option.FindOneOptionDto;
import tn.enicarthage.auditmanagementback.model.TypeQuestion;

import java.util.List;

public record FindOneQuestionDto(Long id,
                                 String title,
                                 List<FindOneOptionDto> options,
                                 Long reponseId,
                                 Long selectedOptionId,
                                 Integer score) {
}
