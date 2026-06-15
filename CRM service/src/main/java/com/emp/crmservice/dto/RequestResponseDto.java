package com.emp.crmservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RequestResponseDto {
    private Long requestId;
    private Long customerId;
    private String customerName;
    private String customerEmail;
    private String requestType;
    private String subject;
    private String message;
    private String status;
    private String adminReply;
    private Integer loyaltyPoints;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
