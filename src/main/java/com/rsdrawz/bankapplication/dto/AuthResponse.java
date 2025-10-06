// dto/AuthResponse.java
package com.rsdrawz.bankapplication.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String token;
}
