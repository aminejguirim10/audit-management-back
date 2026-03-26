package tn.enicarthage.auditmanagementback.controller;

import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.AddTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.TypeAudit.UpdateTypeAuditDto;
import tn.enicarthage.auditmanagementback.dto.ApiResponse;
import tn.enicarthage.auditmanagementback.service.TypeAuditService;

@RestController
@RequestMapping("/types-audits")
@AllArgsConstructor
public class TypeAuditController {

    private final TypeAuditService typeAuditService;

    @PostMapping
    public ApiResponse<?> add(@RequestBody @Valid AddTypeAuditDto dto) {
        return new ApiResponse<>(typeAuditService.add(dto));
    }

    @GetMapping
    public ApiResponse<?> findAll() {
        return new ApiResponse<>(typeAuditService.findAll());
    }

    @GetMapping("/{id}")
    public ApiResponse<?> findById(@PathVariable Long id) {
        return new ApiResponse<>(typeAuditService.findById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id,
                                 @RequestBody UpdateTypeAuditDto dto) {
        return new ApiResponse<>(typeAuditService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        typeAuditService.delete(id);
        return new ApiResponse<>("Deleted successfully");
    }
}