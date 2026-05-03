package tn.enicarthage.auditmanagementback.dto.Idea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.CategoryIdea;
import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.IdeaStatus;

import java.util.List;

public record  FindOneIdeaDto (
    Long id,
    String title,
    String description,
    CategoryIdea category,
    IdeaStatus status,
    Department department,
    int voteCount,
    List<CommentSummaryDto> comments,
    String studentName,
    boolean isVoted)
{}
