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
        ApiResponse<Object> response = new ApiResponse<>();
        response.setData(typeAuditService.add(dto));
        response.setSuccess(true);
        response.setMessage("TypeAudit created successfully");
        return response;
    }

    @GetMapping
    public ApiResponse<?> findAll() {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setData(typeAuditService.findAll());
        response.setSuccess(true);
        response.setMessage("Success");
        return response;
    }

    @GetMapping("/{id}")
    public ApiResponse<?> findById(@PathVariable Long id) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setData(typeAuditService.findById(id));
        response.setSuccess(true);
        response.setMessage("Success");
        return response;
    }

    @PutMapping("/{id}")
    public ApiResponse<?> update(@PathVariable Long id,
                                 @RequestBody UpdateTypeAuditDto dto) {
        ApiResponse<Object> response = new ApiResponse<>();
        response.setData(typeAuditService.update(id, dto));
        response.setSuccess(true);
        response.setMessage("TypeAudit updated successfully");
        return response;
    }

    @DeleteMapping("/{id}")
    public ApiResponse<?> delete(@PathVariable Long id) {
        ApiResponse<Object> response = new ApiResponse<>();
        typeAuditService.delete(id);
        response.setData(null);
        response.setSuccess(true);
        response.setMessage("TypeAudit deleted successfully");
        return response;
    }
}