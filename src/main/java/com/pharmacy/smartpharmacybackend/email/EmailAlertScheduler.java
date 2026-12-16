
package com.pharmacy.smartpharmacybackend.email;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.pharmacy.smartpharmacybackend.Medicine;
import com.pharmacy.smartpharmacybackend.MedicineRepository;

@Service
public class EmailAlertScheduler {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailAlertScheduler.class);

    private static final int LOW_STOCK_LIMIT = 20;
    private static final int EXPIRY_WARNING_DAYS = 30;

    private static final String LOW_STOCK = "LOW_STOCK";
    private static final String EXPIRING_SOON = "EXPIRING_SOON";
    private static final String EXPIRED = "EXPIRED";

    private final MedicineRepository medicineRepository;
    private final EmailAlertStateRepository stateRepository;
    private final EmailService emailService;
    private final String recipientEmail;

    public EmailAlertScheduler(
            MedicineRepository medicineRepository,
            EmailAlertStateRepository stateRepository,
            EmailService emailService,
            @Value("${spring.mail.username}") String recipientEmail) {

        this.medicineRepository = medicineRepository;
        this.stateRepository = stateRepository;
        this.emailService = emailService;
        this.recipientEmail = recipientEmail;
    }

    // Check low stock every minute.
    @Scheduled(fixedDelay = 60000, initialDelay = 10000)
    public void checkLowStockAlerts() {

        List<Medicine> newlyLowStock = new ArrayList<>();

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {

            Optional<EmailAlertState> existing =
                    stateRepository.findByMedicineIdAndAlertType(
                            medicine.getId(), LOW_STOCK);

            if (medicine.getQuantity() <= LOW_STOCK_LIMIT) {

                if (existing.isEmpty()) {
                    newlyLowStock.add(medicine);
                }

            } else {

                // Reset alert when stock becomes available again.
                existing.ifPresent(stateRepository::delete);
            }
        }

        if (newlyLowStock.isEmpty()) {
            return;
        }

        StringBuilder message = new StringBuilder();

        message.append("SmartPharma Low Stock Alert\n\n");

        for (Medicine medicine : newlyLowStock) {

            message.append("Medicine: ")
                    .append(medicine.getMedicineName())
                    .append("\nBatch: ")
                    .append(medicine.getBatchNumber())
                    .append("\nAvailable Quantity: ")
                    .append(medicine.getQuantity())
                    .append("\n\n");
        }

        try {

            emailService.sendEmail(
                    recipientEmail,
                    "SmartPharma - Low Stock Alert",
                    message.toString());

            LocalDateTime sentAt = LocalDateTime.now();

            for (Medicine medicine : newlyLowStock) {

                stateRepository.save(
                        new EmailAlertState(
                                medicine.getId(),
                                LOW_STOCK,
                                null,
                                sentAt));
            }

            logger.info("LOW STOCK EMAIL SENT SUCCESSFULLY");

        } catch (Exception exception) {

            logger.error("LOW STOCK EMAIL FAILED", exception);
        }
    }

    // Check expiry alerts when the backend starts and every 24 hours.
    @Scheduled(
        fixedDelay = 86400000,
        initialDelay = 15000
    )
    public void checkExpiryAlerts() {

        LocalDate today = LocalDate.now();

        LocalDate next30Days =
                today.plusDays(EXPIRY_WARNING_DAYS);

        List<Medicine> newlyExpiring = new ArrayList<>();
        List<Medicine> newlyExpired = new ArrayList<>();

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {

            LocalDate expiryDate = medicine.getExpiryDate();

            resetOldExpiryState(
                    medicine.getId(), EXPIRING_SOON, expiryDate);

            resetOldExpiryState(
                    medicine.getId(), EXPIRED, expiryDate);

            if (expiryDate == null) {
                continue;
            }

            if (expiryDate.isBefore(today)) {

                if (!stateRepository.existsByMedicineIdAndAlertType(
                        medicine.getId(), EXPIRED)) {

                    newlyExpired.add(medicine);
                }

            } else if (!expiryDate.isAfter(next30Days)) {

                if (!stateRepository.existsByMedicineIdAndAlertType(
                        medicine.getId(), EXPIRING_SOON)) {

                    newlyExpiring.add(medicine);
                }
            }
        }

        sendExpiryEmail(
                newlyExpiring,
                EXPIRING_SOON,
                "SmartPharma - Medicine Expiry Alert",
                "Medicines Expiring Soon");

        sendExpiryEmail(
                newlyExpired,
                EXPIRED,
                "SmartPharma - Expired Medicine Alert",
                "Expired Medicines");
    }

    // Clear old alert records if the expiry date changes.
    private void resetOldExpiryState(
            Long medicineId,
            String alertType,
            LocalDate currentExpiryDate) {

        stateRepository.findByMedicineIdAndAlertType(
                medicineId, alertType)
                .ifPresent(state -> {

                    if (!Objects.equals(
                            state.getExpiryDate(),
                            currentExpiryDate)) {

                        stateRepository.delete(state);
                    }
                });
    }

    // Send one email containing all newly identified medicines.
    private void sendExpiryEmail(
            List<Medicine> medicines,
            String alertType,
            String subject,
            String heading) {

        if (medicines.isEmpty()) {
            return;
        }

        StringBuilder message = new StringBuilder();

        message.append(heading).append("\n\n");

        for (Medicine medicine : medicines) {

            message.append("Medicine: ")
                    .append(medicine.getMedicineName())
                    .append("\nBatch: ")
                    .append(medicine.getBatchNumber())
                    .append("\nExpiry Date: ")
                    .append(medicine.getExpiryDate())
                    .append("\n\n");
        }

        try {

            emailService.sendEmail(
                    recipientEmail,
                    subject,
                    message.toString());

            LocalDateTime sentAt = LocalDateTime.now();

            for (Medicine medicine : medicines) {

                stateRepository.save(
                        new EmailAlertState(
                                medicine.getId(),
                                alertType,
                                medicine.getExpiryDate(),
                                sentAt));
            }

            logger.info("{} EMAIL SENT SUCCESSFULLY", alertType);

        } catch (Exception exception) {

            logger.error("{} EMAIL FAILED", alertType, exception);
        }
    }
}

