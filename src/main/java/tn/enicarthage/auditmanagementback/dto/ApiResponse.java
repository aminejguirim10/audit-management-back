package tn.enicarthage.auditmanagementback.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiResponse<T> {

    private T data;
    private boolean success;
    private String message;}

