package com.bloodbank.repository;

import com.bloodbank.entity.DonorAppointment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DonorAppointmentRepository extends JpaRepository<DonorAppointment, Long> {
    List<DonorAppointment> findByDonorId(Long donorId);
    List<DonorAppointment> findByStatus(DonorAppointment.Status status);
}
