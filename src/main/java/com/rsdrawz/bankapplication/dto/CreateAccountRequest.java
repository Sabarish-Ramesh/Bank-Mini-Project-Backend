// dto/CreateAccountRequest.java
package com.rsdrawz.bankapplication.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateAccountRequest {
    //    @NotBlank private String accountNo;
    @NotNull   @Positive(message = "Initial balance must be greater than 0")
    private Double initialBalance;
    @NotBlank
    private String accountType;
//    @NotBlank private String customerId;
}
