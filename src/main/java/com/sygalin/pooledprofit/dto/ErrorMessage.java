package com.sygalin.pooledprofit.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ErrorMessage {
    private String defaultMessage;
    private String objectName;
    private String field;
    private String rejectedValue;
    private boolean bindingFailure;
    private String code;
}
