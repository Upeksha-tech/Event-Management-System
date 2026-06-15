package com.emp.staff.controller;

import com.emp.staff.model.Staff;
import com.emp.staff.view.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin(origins = "*")
public class StaffController {

    @Autowired
    private StaffRepository staffRepository;

    @Autowired
    private RestTemplate restTemplate;

    private final String NOTIFICATION_SERVICE_URL = "http://localhost:8086/api/notifications";

    @PostMapping
    public ResponseEntity<Staff> addStaff(@RequestBody Staff staff) {
        Staff savedStaff = staffRepository.save(staff);
        sendNotification("New Staff Added", "Staff " + staff.getName() + " has been added with role " + staff.getRole());
        return new ResponseEntity<>(savedStaff, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Staff>> getAllStaff() {
        return ResponseEntity.ok(staffRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(@PathVariable Long id) {
        Optional<Staff> staff = staffRepository.findById(id);
        return staff.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Staff> updateStaff(@PathVariable Long id, @RequestBody Staff staffDetails) {
        return staffRepository.findById(id).map(staff -> {
            boolean taskChanged = staffDetails.getTask() != null && !staffDetails.getTask().equals(staff.getTask());
            
            staff.setName(staffDetails.getName());
            staff.setRole(staffDetails.getRole());
            staff.setTask(staffDetails.getTask());
            staff.setStatus(staffDetails.getStatus());
            Staff updatedStaff = staffRepository.save(staff);

            if (taskChanged) {
                sendNotification("Task Assigned", "A new task has been assigned to " + staff.getName() + ": " + staff.getTask());
            }

            return ResponseEntity.ok(updatedStaff);
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(@PathVariable Long id) {
        return staffRepository.findById(id).map(staff -> {
            staffRepository.delete(staff);
            sendNotification("Staff Removed", "Staff " + staff.getName() + " has been removed from the system.");
            return ResponseEntity.ok().<Void>build();
        }).orElseGet(() -> ResponseEntity.notFound().build());
    }

    private void sendNotification(String subject, String message) {
        try {
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("subject", subject);
            requestBody.put("message", message);
            restTemplate.postForEntity(NOTIFICATION_SERVICE_URL, requestBody, Object.class);
        } catch (Exception e) {
            System.err.println("Failed to send notification: " + e.getMessage());
        }
    }
}
