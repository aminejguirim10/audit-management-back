package tn.enicarthage.auditmanagementback.controller;

import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.enicarthage.auditmanagementback.service.TypeAuditService;

@RestController
@RequestMapping("/types-audits")
@AllArgsConstructor
public class TypeAuditController {
    private final TypeAuditService typeAuditService;

}
