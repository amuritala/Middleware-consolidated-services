package com.banking.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Branch {
    @JsonProperty("branch_code")
    private String branchCode;

    @JsonProperty("branch_name")
    private String branchName;
}
