// dto/AuthRequest.java
package com.rsdrawz.bankapplication.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuthRequest {
    @NotBlank private String username; // email
    @NotBlank private String password;
//    @NotBlank private String role;
}
