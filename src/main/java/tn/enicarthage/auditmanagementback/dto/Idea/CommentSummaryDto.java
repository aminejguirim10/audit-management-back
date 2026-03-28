package tn.enicarthage.auditmanagementback.dto.Idea;

import java.time.LocalDate;

public record CommentSummaryDto(String content,
                                LocalDate createdAt,
                                String studentName
) {
}
