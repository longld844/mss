package com.se1853_jv.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WrapperApiResponse {
    private int status;
    private String message;
    private Object data;
    private LocalDateTime timestamp;
    
    public static WrapperApiResponse success(Object data) {
        return WrapperApiResponse.builder()
                .status(200)
                .message("Success")
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static WrapperApiResponse success(String message, Object data) {
        return WrapperApiResponse.builder()
                .status(200)
                .message(message)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }
    
    public static WrapperApiResponse error(int status, String message) {
        return WrapperApiResponse.builder()
                .status(status)
                .message(message)
                .data(null)
                .timestamp(LocalDateTime.now())
                .build();
    }
}

