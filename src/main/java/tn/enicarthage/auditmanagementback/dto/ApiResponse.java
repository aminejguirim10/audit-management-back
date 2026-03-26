package tn.enicarthage.auditmanagementback.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ApiResponse<T> {

    private T data;
    private boolean success;
    private String message;

    public ApiResponse(T data) {
        this.data = data;
        this.success = true;
        this.message = "OK";
    }

    public ApiResponse(T data, String message) {
        this.data = data;
        this.success = true;
        this.message = message;
    }

    public ApiResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
}


