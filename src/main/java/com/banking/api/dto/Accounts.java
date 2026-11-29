package com.banking.api.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Accounts {
  private String bankCode;
  private String bankName;
  private String accountNumber;
  private String accountName;

}
