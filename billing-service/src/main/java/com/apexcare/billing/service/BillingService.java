package com.apexcare.billing.service;

import com.apexcare.billing.entity.Bill;
import com.apexcare.billing.repository.BillingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BillingService {

    @Autowired
    private BillingRepository billingRepository;

    public Bill generateBill(Bill bill) {
        // Default status if not provided
        if (bill.getStatus() == null || bill.getStatus().isBlank()) {
            bill.setStatus("PENDING");
        }
        return billingRepository.save(bill);
    }

    public List<Bill> getAllBills() {
        return billingRepository.findAll();
    }

    public Optional<Bill> getBillById(Long id) {
        return billingRepository.findById(id);
    }

    public List<Bill> getBillsByPatient(Long patientId) {
        return billingRepository.findByPatientId(patientId);
    }

    public Bill updateBill(Long id, Bill updated) {
        Bill existing = billingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bill not found with id: " + id));

        existing.setPatientId(updated.getPatientId());
        existing.setAmount(updated.getAmount());
        existing.setStatus(updated.getStatus());
        return billingRepository.save(existing);
    }

    public void deleteBill(Long id) {
        if (!billingRepository.existsById(id)) {
            throw new RuntimeException("Bill not found with id: " + id);
        }
        billingRepository.deleteById(id);
    }
}