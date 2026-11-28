package com.apexcare.billing;

import com.apexcare.billing.entity.Bill;
import com.apexcare.billing.repository.BillingRepository;
import com.apexcare.billing.service.BillingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class BillingServiceTest {

    @Mock
    private BillingRepository billingRepository;

    @InjectMocks
    private BillingService billingService;

    @Test
    public void testGenerateBill_DefaultsToPendingWhenStatusIsNull() {
        // Arrange
        Bill newBill = new Bill(null, 1L, 1500.0, null); // Notice status is null
        
        // Mock repository to return whatever was passed to save()
        when(billingRepository.save(any(Bill.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Bill result = billingService.generateBill(newBill);

        // Assert
        assertNotNull(result);
        assertEquals("PENDING", result.getStatus()); // Verifies the business logic!
    }

    @Test
    public void testGenerateBill_KeepsProvidedStatus() {
        // Arrange
        Bill newBill = new Bill(null, 1L, 2500.0, "PAID");
        
        when(billingRepository.save(any(Bill.class))).thenAnswer(i -> i.getArgument(0));

        // Act
        Bill result = billingService.generateBill(newBill);

        // Assert
        assertEquals("PAID", result.getStatus());
    }
}