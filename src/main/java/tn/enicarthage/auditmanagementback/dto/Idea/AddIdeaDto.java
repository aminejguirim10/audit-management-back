package tn.enicarthage.auditmanagementback.dto.Idea;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.enicarthage.auditmanagementback.model.*;

import java.util.List;

public record AddIdeaDto(
        @NotBlank(message = "Titre est requis!")
        String title,
        @NotBlank(message = "Description est rquise!")
        String description,
        @NotNull(message = "Categorie est requise!")
        CategoryIdea category,
        @NotNull(message = "Departement est requis!")
        Department department,
        @NotNull(message = "Etudiant est requis!")
        Long studentId

) {}
