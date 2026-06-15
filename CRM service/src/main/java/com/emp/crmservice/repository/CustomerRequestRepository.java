package com.emp.crmservice.repository;

import com.emp.crmservice.model.CustomerRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CustomerRequestRepository extends JpaRepository<CustomerRequest, Long> {
    List<CustomerRequest> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
    List<CustomerRequest> findByRequestTypeOrderByCreatedAtDesc(String requestType);
}
