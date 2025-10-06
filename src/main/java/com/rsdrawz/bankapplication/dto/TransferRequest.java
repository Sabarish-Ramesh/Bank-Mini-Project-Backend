// dto/TransferRequest.java
package com.rsdrawz.bankapplication.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class TransferRequest {
    @NotBlank private String fromAccountNo;
    @NotBlank private String toAccountNo;
    @Positive  private Double amount;
}
