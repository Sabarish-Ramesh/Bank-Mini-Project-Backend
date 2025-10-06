// dto/CustomerDto.java
package com.rsdrawz.bankapplication.dto;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CustomerDto {
    private String customerId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private String role;
}
