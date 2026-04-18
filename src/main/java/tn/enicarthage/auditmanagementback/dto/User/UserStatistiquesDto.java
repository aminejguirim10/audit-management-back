package tn.enicarthage.auditmanagementback.dto.User;

import java.util.Map;

public record UserStatistiquesDto(
        long totalUtilisateurs,
        Map<String, Long> parRole,
        Map<String, Long> parDepartement
) {}