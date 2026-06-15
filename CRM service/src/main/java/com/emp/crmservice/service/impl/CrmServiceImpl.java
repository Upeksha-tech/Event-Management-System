package com.emp.crmservice.service.impl;

import com.emp.crmservice.dto.ReplyRequestDto;
import com.emp.crmservice.dto.RequestCreateDto;
import com.emp.crmservice.dto.RequestResponseDto;
import com.emp.crmservice.model.Customer;
import com.emp.crmservice.model.CustomerRequest;
import com.emp.crmservice.repository.CustomerRepository;
import com.emp.crmservice.repository.CustomerRequestRepository;
import com.emp.crmservice.service.CrmService;
import com.emp.crmservice.service.NotificationClientService;
import com.emp.crmservice.view.CrmView;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CrmServiceImpl implements CrmService {

    public static final String TYPE_INQUIRY = "INQUIRY";
    public static final String TYPE_FEEDBACK = "FEEDBACK";
    public static final String TYPE_COMPLAINT = "COMPLAINT";
    public static final String STATUS_OPEN = "OPEN";
    public static final String STATUS_REPLIED = "REPLIED";
    public static final String STATUS_RESOLVED = "RESOLVED";

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerRequestRepository requestRepository;

    @Autowired
    private CrmView crmView;

    @Autowired
    private NotificationClientService notificationClient;

    @Override
    public RequestResponseDto submitInquiry(Long customerId, String name, String email, RequestCreateDto dto) {
        validateCreateDto(dto);
        Customer customer = upsertCustomer(customerId, name, email, null, 5);
        CustomerRequest request = createRequest(customerId, TYPE_INQUIRY, dto);
        notificationClient.sendNotificationAsync(null, "New Customer Inquiry",
                "Inquiry #" + request.getRequestId() + " from " + name + ": " + dto.getSubject());
        notificationClient.sendNotificationAsync(customerId, "Inquiry Submitted",
                "Your inquiry \"" + dto.getSubject() + "\" has been received. We will respond shortly.");
        return crmView.toRequestResponse(request, customer);
    }

    @Override
    public RequestResponseDto submitFeedback(Long customerId, String name, String email, RequestCreateDto dto) {
        validateCreateDto(dto);
        Customer customer = upsertCustomer(customerId, name, email, dto.getMessage(), 10);
        CustomerRequest request = createRequest(customerId, TYPE_FEEDBACK, dto);
        notificationClient.sendNotificationAsync(null, "New Customer Feedback",
                "Feedback #" + request.getRequestId() + " from " + name + ": " + dto.getSubject());
        notificationClient.sendNotificationAsync(customerId, "Feedback Submitted",
                "Thank you for your feedback! You earned 10 loyalty points.");
        return crmView.toRequestResponse(request, customer);
    }

    @Override
    public RequestResponseDto submitComplaint(Long customerId, String name, String email, RequestCreateDto dto) {
        validateCreateDto(dto);
        Customer customer = upsertCustomer(customerId, name, email, null, 0);
        CustomerRequest request = createRequest(customerId, TYPE_COMPLAINT, dto);
        notificationClient.sendNotificationAsync(null, "New Customer Complaint",
                "Complaint #" + request.getRequestId() + " from " + name + ": " + dto.getSubject());
        notificationClient.sendNotificationAsync(customerId, "Complaint Submitted",
                "Your complaint \"" + dto.getSubject() + "\" has been logged. Our team will review it.");
        return crmView.toRequestResponse(request, customer);
    }

    @Override
    public List<RequestResponseDto> getOwnRequests(Long customerId) {
        List<CustomerRequest> requests = requestRepository.findByCustomerIdOrderByCreatedAtDesc(customerId);
        Customer customer = customerRepository.findById(customerId).orElse(null);
        Map<Long, Customer> map = customer != null
                ? Map.of(customerId, customer)
                : Map.of();
        return crmView.toRequestResponseList(requests, map);
    }

    @Override
    public List<RequestResponseDto> getAllInquiries() {
        return getByType(TYPE_INQUIRY);
    }

    @Override
    public List<RequestResponseDto> getAllFeedback() {
        return getByType(TYPE_FEEDBACK);
    }

    @Override
    public List<RequestResponseDto> getAllComplaints() {
        return getByType(TYPE_COMPLAINT);
    }

    @Override
    public RequestResponseDto replyToInquiry(Long requestId, ReplyRequestDto dto) {
        if (dto.getReply() == null || dto.getReply().isBlank()) {
            throw new RuntimeException("Reply message is required.");
        }
        CustomerRequest request = findRequest(requestId, TYPE_INQUIRY);
        if (STATUS_REPLIED.equals(request.getStatus())) {
            throw new RuntimeException("This inquiry has already been replied to.");
        }
        request.setAdminReply(dto.getReply());
        request.setStatus(STATUS_REPLIED);
        request.setUpdatedAt(LocalDateTime.now());
        CustomerRequest saved = requestRepository.save(request);
        Customer customer = customerRepository.findById(saved.getCustomerId()).orElse(null);
        if (customer != null) {
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() + 5);
            customerRepository.save(customer);
        }
        notificationClient.sendNotificationAsync(saved.getCustomerId(), "Inquiry Reply",
                "Reply to your inquiry \"" + saved.getSubject() + "\": " + dto.getReply());
        return crmView.toRequestResponse(saved, customer);
    }

    @Override
    public RequestResponseDto resolveComplaint(Long requestId, ReplyRequestDto dto) {
        if (dto.getReply() == null || dto.getReply().isBlank()) {
            throw new RuntimeException("Resolution notes are required.");
        }
        CustomerRequest request = findRequest(requestId, TYPE_COMPLAINT);
        if (STATUS_RESOLVED.equals(request.getStatus())) {
            throw new RuntimeException("This complaint has already been resolved.");
        }
        request.setAdminReply(dto.getReply());
        request.setStatus(STATUS_RESOLVED);
        request.setUpdatedAt(LocalDateTime.now());
        CustomerRequest saved = requestRepository.save(request);
        Customer customer = customerRepository.findById(saved.getCustomerId()).orElse(null);
        if (customer != null) {
            customer.setLoyaltyPoints(customer.getLoyaltyPoints() + 15);
            customerRepository.save(customer);
        }
        notificationClient.sendNotificationAsync(saved.getCustomerId(), "Complaint Resolved",
                "Your complaint \"" + saved.getSubject() + "\" has been resolved: " + dto.getReply());
        notificationClient.sendNotificationAsync(null, "Complaint Resolved",
                "Complaint #" + requestId + " has been marked as resolved.");
        return crmView.toRequestResponse(saved, customer);
    }

    private List<RequestResponseDto> getByType(String type) {
        List<CustomerRequest> requests = requestRepository.findByRequestTypeOrderByCreatedAtDesc(type);
        Map<Long, Customer> customerMap = customerRepository.findAll().stream()
                .collect(Collectors.toMap(Customer::getCustomerId, Function.identity()));
        return crmView.toRequestResponseList(requests, customerMap);
    }

    private Customer upsertCustomer(Long customerId, String name, String email, String feedback, int pointsToAdd) {
        Customer customer = customerRepository.findById(customerId).orElse(null);
        if (customer == null) {
            customer = new Customer();
            customer.setCustomerId(customerId);
            customer.setName(name);
            customer.setEmail(email);
            customer.setFeedback(feedback);
            customer.setLoyaltyPoints(pointsToAdd);
            return customerRepository.save(customer);
        }
        customer.setName(name);
        customer.setEmail(email);
        if (feedback != null) {
            customer.setFeedback(feedback);
        }
        customer.setLoyaltyPoints(customer.getLoyaltyPoints() + pointsToAdd);
        return customerRepository.save(customer);
    }

    private CustomerRequest createRequest(Long customerId, String type, RequestCreateDto dto) {
        LocalDateTime now = LocalDateTime.now();
        CustomerRequest request = new CustomerRequest();
        request.setCustomerId(customerId);
        request.setRequestType(type);
        request.setSubject(dto.getSubject());
        request.setMessage(dto.getMessage());
        request.setStatus(STATUS_OPEN);
        request.setCreatedAt(now);
        request.setUpdatedAt(now);
        return requestRepository.save(request);
    }

    private CustomerRequest findRequest(Long requestId, String expectedType) {
        CustomerRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found."));
        if (!expectedType.equals(request.getRequestType())) {
            throw new RuntimeException("Invalid request type for this operation.");
        }
        return request;
    }

    private void validateCreateDto(RequestCreateDto dto) {
        if (dto.getSubject() == null || dto.getSubject().isBlank()) {
            throw new RuntimeException("Subject is required.");
        }
        if (dto.getMessage() == null || dto.getMessage().isBlank()) {
            throw new RuntimeException("Message is required.");
        }
    }
}
