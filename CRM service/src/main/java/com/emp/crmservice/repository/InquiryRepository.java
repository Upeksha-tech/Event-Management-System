package com.emp.crmservice.repository;

import com.emp.crmservice.model.Inquiry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InquiryRepository extends JpaRepository<Inquiry, Long> {
    List<Inquiry> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<Inquiry> findAllByOrderByCreatedAtDesc();
    List<Inquiry> findByStatusOrderByCreatedAtDesc(String status);
}
