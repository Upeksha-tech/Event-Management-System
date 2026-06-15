package com.emp.crmservice.view;

import com.emp.crmservice.dto.RequestResponseDto;
import com.emp.crmservice.model.Customer;
import com.emp.crmservice.model.CustomerRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class CrmView {

    public RequestResponseDto toRequestResponse(CustomerRequest request, Customer customer) {
        RequestResponseDto dto = new RequestResponseDto();
        dto.setRequestId(request.getRequestId());
        dto.setCustomerId(request.getCustomerId());
        dto.setRequestType(request.getRequestType());
        dto.setSubject(request.getSubject());
        dto.setMessage(request.getMessage());
        dto.setStatus(request.getStatus());
        dto.setAdminReply(request.getAdminReply());
        dto.setCreatedAt(request.getCreatedAt());
        dto.setUpdatedAt(request.getUpdatedAt());
        if (customer != null) {
            dto.setCustomerName(customer.getName());
            dto.setCustomerEmail(customer.getEmail());
            dto.setLoyaltyPoints(customer.getLoyaltyPoints());
        }
        return dto;
    }

    public List<RequestResponseDto> toRequestResponseList(List<CustomerRequest> requests, Map<Long, Customer> customerMap) {
        return requests.stream()
                .map(req -> toRequestResponse(req, customerMap.get(req.getCustomerId())))
                .collect(Collectors.toList());
    }
}
