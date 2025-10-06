// dto/CreateCustomerRequest.java
package com.rsdrawz.bankapplication.dto;
import jakarta.validation.constraints.*;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class CreateCustomerRequest {
    //    @NotBlank private String customerId;
    @NotBlank private String name;
    @NotBlank private String address;
    @NotBlank private String phone;
    @Email @NotBlank private String email;
    @NotBlank private String password;
}
