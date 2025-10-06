// dto/TransactionDto.java
package com.rsdrawz.bankapplication.dto;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransactionDto {
    private String accountNo;
    private Double amount;
    private String type;
    private LocalDateTime timestamp;
}
