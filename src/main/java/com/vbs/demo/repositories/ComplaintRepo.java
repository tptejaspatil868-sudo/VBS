
package com.vbs.demo.repositories;

import com.vbs.demo.models.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ComplaintRepo extends JpaRepository<Complaint, Integer> {

    // Get complaints of one customer
    List<Complaint> findAllByUserIdOrderByCreatedAtDescIdDesc(int userId);

    // Get latest complaints for admin
    List<Complaint> findTop100ByOrderByCreatedAtDescIdDesc();
}
