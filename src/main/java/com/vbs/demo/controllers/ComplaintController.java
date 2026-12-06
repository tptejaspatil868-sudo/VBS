package com.vbs.demo.controllers;

import com.vbs.demo.dto.ComplaintRequestDto;
import com.vbs.demo.dto.ComplaintUpdateDto;
import com.vbs.demo.models.Complaint;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.ComplaintRepo;
import com.vbs.demo.repositories.UserRepo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class ComplaintController {

    @Autowired
    ComplaintRepo complaintRepo;

    @Autowired
    UserRepo userRepo;

    // CUSTOMER: Submit a complaint
    @PostMapping("/complaints/{userId}")
    public ResponseEntity<?> submitComplaint(
            @PathVariable int userId,
            @RequestBody ComplaintRequestDto obj) {

        User user = userRepo.findById(userId).orElse(null);

        if (user == null ||
                !"Customer".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        if (obj.getSubject() == null ||
                obj.getSubject().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Subject is required");
        }

        if (obj.getDescription() == null ||
                obj.getDescription().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Description is required");
        }

        if (obj.getSubject().length() > 150 ||
                obj.getDescription().length() > 2000) {
            return ResponseEntity.badRequest().body("Complaint is too long");
        }

        Complaint complaint = new Complaint();

        complaint.setUserId(userId);
        complaint.setSubject(obj.getSubject().trim());
        complaint.setDescription(obj.getDescription().trim());
        complaint.setStatus("OPEN");

        complaintRepo.save(complaint);

        return ResponseEntity.ok("Complaint submitted successfully");
    }

    // CUSTOMER: View own complaints
    @GetMapping("/complaints/{userId}")
    public ResponseEntity<?> getCustomerComplaints(
            @PathVariable int userId) {

        User user = userRepo.findById(userId).orElse(null);

        if (user == null ||
                !"Customer".equalsIgnoreCase(user.getRole())) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        List<Complaint> complaints =
                complaintRepo.findAllByUserIdOrderByCreatedAtDescIdDesc(userId);

        return ResponseEntity.ok(complaints);
    }

    // ADMIN: View all complaints
    @GetMapping("/admin/complaints/{adminId}")
    public ResponseEntity<?> getAllComplaints(
            @PathVariable int adminId) {

        User admin = userRepo.findById(adminId).orElse(null);

        if (admin == null ||
                !"Admin".equalsIgnoreCase(admin.getRole())) {
            return ResponseEntity.status(403).body("Admin access required");
        }

        return ResponseEntity.ok(
                complaintRepo.findTop100ByOrderByCreatedAtDescIdDesc()
        );
    }

    // ADMIN: Update complaint status and reply
    @PutMapping("/admin/complaints/{adminId}/{complaintId}")
    public ResponseEntity<?> updateComplaint(
            @PathVariable int adminId,
            @PathVariable int complaintId,
            @RequestBody ComplaintUpdateDto obj) {

        User admin = userRepo.findById(adminId).orElse(null);

        if (admin == null ||
                !"Admin".equalsIgnoreCase(admin.getRole())) {
            return ResponseEntity.status(403).body("Admin access required");
        }

        Complaint complaint =
                complaintRepo.findById(complaintId).orElse(null);

        if (complaint == null) {
            return ResponseEntity.notFound().build();
        }

        if (obj.getStatus() == null ||
                !(obj.getStatus().equals("OPEN") ||
                        obj.getStatus().equals("IN_PROGRESS") ||
                        obj.getStatus().equals("RESOLVED"))) {
            return ResponseEntity.badRequest().body("Invalid complaint status");
        }

        if (obj.getAdminReply() != null &&
                obj.getAdminReply().length() > 2000) {
            return ResponseEntity.badRequest().body("Reply is too long");
        }

        complaint.setStatus(obj.getStatus());
        complaint.setAdminReply(
                obj.getAdminReply() == null
                        ? ""
                        : obj.getAdminReply().trim()
        );

        complaintRepo.save(complaint);

        return ResponseEntity.ok("Complaint updated successfully");
    }
}
