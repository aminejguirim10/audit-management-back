package tn.enicarthage.auditmanagementback.controller;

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
public class TypeAuditController {

    private final TypeAuditService typeAuditService;

    @PostMapping
    public ApiResponse<FindOneTypeAuditDto> add(@RequestBody @Valid AddTypeAuditDto dto) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.add(dto));
        response.setMessage("Type d'audit créé avec succès");
        return response;
    }

    @GetMapping
    public ApiResponse<List<FindOneTypeAuditDto>> findAll() {
        ApiResponse<List<FindOneTypeAuditDto>> response = new ApiResponse<>();
        response.setData(typeAuditService.findAll());
        response.setMessage("Liste récupérée avec succès");
        return response;
    }

    @GetMapping("/{id}")
    public ApiResponse<FindOneTypeAuditDto> findById(@PathVariable Long id) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.findById(id));
        response.setMessage("Type d'audit récupéré avec succès");
        return response;
    }

    @PutMapping("/{id}")
    public ApiResponse<FindOneTypeAuditDto> update(@PathVariable Long id,
                                                   @RequestBody UpdateTypeAuditDto dto) {
        ApiResponse<FindOneTypeAuditDto> response = new ApiResponse<>();
        response.setData(typeAuditService.update(id, dto));
        response.setMessage("Type d'audit mis à jour avec succès");
        return response;
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        ApiResponse<Void> response = new ApiResponse<>();
        typeAuditService.delete(id);
        response.setData(null);
        response.setMessage("Type d'audit supprimé avec succès");
        return response;
    }
}