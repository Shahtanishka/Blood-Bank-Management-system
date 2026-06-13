package com.bloodbank.service;

import com.bloodbank.dto.AppointmentDTO;
import com.bloodbank.entity.Donor;
import com.bloodbank.entity.DonorAppointment;
import com.bloodbank.repository.DonorAppointmentRepository;
import com.bloodbank.repository.DonorRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;
    private final DonorAppointmentRepository appointmentRepository;
    private final BloodInventoryService inventoryService;

    public DonorService(DonorRepository donorRepository,
                        DonorAppointmentRepository appointmentRepository,
                        BloodInventoryService inventoryService) {
        this.donorRepository = donorRepository;
        this.appointmentRepository = appointmentRepository;
        this.inventoryService = inventoryService;
    }

    public DonorAppointment bookAppointment(String email, AppointmentDTO dto) {
        Donor donor = donorRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Donor not found"));

        DonorAppointment appt = new DonorAppointment();
        appt.setDonor(donor);
        appt.setBloodType(dto.getBloodType());
        appt.setAppointmentDate(dto.getAppointmentDate());
        appt.setStatus(DonorAppointment.Status.PENDING);
        return appointmentRepository.save(appt);
    }

    public List<DonorAppointment> getMyAppointments(String email) {
        Donor donor = donorRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Donor not found"));
        return appointmentRepository.findByDonorId(donor.getId());
    }

    public DonorAppointment approveAppointment(Long appointmentId) {
        DonorAppointment appt = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found"));
        appt.setStatus(DonorAppointment.Status.APPROVED);
        // Update stock when approved
        inventoryService.addUnits(appt.getBloodType(), 1);
        return appointmentRepository.save(appt);
    }

    public List<DonorAppointment> getPendingAppointments() {
        return appointmentRepository.findByStatus(DonorAppointment.Status.PENDING);
    }
}
