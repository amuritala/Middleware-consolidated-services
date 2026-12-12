package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SignatureDetail {
    private Integer specimenSeqNo;
    private String sigText;
    private String fileType;
}
