// dto/AccountDto.java
package com.rsdrawz.bankapplication.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AccountDto {
    private String accountNo;
    private Double balance;
    private String accountType;
    private String customerId;
}
