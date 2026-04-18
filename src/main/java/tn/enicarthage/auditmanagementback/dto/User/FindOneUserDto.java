package tn.enicarthage.auditmanagementback.dto.User;

import tn.enicarthage.auditmanagementback.model.Department;
import tn.enicarthage.auditmanagementback.model.Role;

public record FindOneUserDto(
        Long id,
        String name,
        String email,
        String phoneNumber,
        String profilePhotoUrl,
        Role role,
        Department departement
) {}