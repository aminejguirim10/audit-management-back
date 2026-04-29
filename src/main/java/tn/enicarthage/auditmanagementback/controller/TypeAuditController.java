package tn.enicarthage.auditmanagementback.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.FindOneTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.service.TypeAuditService;

import java.util.List;

@RestController
@RequestMapping("/types-audits")
@AllArgsConstructor
@Tag(name = "Types d'audit", description = "Endpoints pour gérer les catégories de types d'audit")
public class TypeAuditController {

    private final TypeAuditService typeAuditService;

    @Operation(summary = "Créer un type d'audit", description = "Crée un type d'audit s'il n'existe pas déjà.")
    @PostMapping
    public ApiResponse<FindOneTypeAuditDto> add(@RequestBody @Valid AddTypeAuditDto dto) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.add(dto));
        response.setMessage("Type d'audit créé avec succès");
        return response;
    }

    @Operation(summary = "Lister les types d'audit", description = "Retourne tous les types d'audit disponibles.")
    @GetMapping
    public ApiResponse<List<FindOneTypeAuditDto>> findAll() {
        ApiResponse<List<FindOneTypeAuditDto>> response = new ApiResponse<>();
        response.setData(typeAuditService.findAll());
        response.setMessage("Liste récupérée avec succès");
        return response;
    }

    @Operation(summary = "Consulter un type d'audit", description = "Retourne un type d'audit à partir de son identifiant.")
    @GetMapping("/{id}")
    public ApiResponse<FindOneTypeAuditDto> findById(@PathVariable Long id) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.findById(id));
        response.setMessage("Type d'audit récupéré avec succès");
        return response;
    }

    @Operation(summary = "Modifier un type d'audit", description = "Met à jour un type d'audit avec les champs fournis.")
    @PutMapping("/{id}")
    public ApiResponse<FindOneTypeAuditDto> update(@PathVariable Long id,
                                                   @RequestBody UpdateTypeAuditDto dto) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.update(id, dto));
        response.setMessage("Type d'audit mis à jour avec succès");
        return response;
    }

    @Operation(summary = "Supprimer un type d'audit", description = "Supprime un type d'audit existant à partir de son identifiant.")
    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ApiResponse<Void> response = new ApiResponse<>();
        typeAuditService.delete(id);
        response.setData(null);
        response.setMessage("Type d'audit supprimé avec succès");
        return response;
    }
}