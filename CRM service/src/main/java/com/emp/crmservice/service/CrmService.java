package com.emp.crmservice.service;

import com.emp.crmservice.dto.ReplyRequestDto;
import com.emp.crmservice.dto.RequestCreateDto;
import com.emp.crmservice.dto.RequestResponseDto;
import java.util.List;

public interface CrmService {
    RequestResponseDto submitInquiry(Long customerId, String name, String email, RequestCreateDto dto);
    RequestResponseDto submitFeedback(Long customerId, String name, String email, RequestCreateDto dto);
    RequestResponseDto submitComplaint(Long customerId, String name, String email, RequestCreateDto dto);
    List<RequestResponseDto> getOwnRequests(Long customerId);
    List<RequestResponseDto> getAllInquiries();
    List<RequestResponseDto> getAllFeedback();
    List<RequestResponseDto> getAllComplaints();
    RequestResponseDto replyToInquiry(Long requestId, ReplyRequestDto dto);
    RequestResponseDto resolveComplaint(Long requestId, ReplyRequestDto dto);
}
