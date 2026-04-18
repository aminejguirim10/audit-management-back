package tn.enicarthage.auditmanagementback.dto.CorrectiveAction;

public record CorrectiveActionItemDto(
        Long id,
        String title,
        String description,
        String tempsEstime,
        String priority
) {
}