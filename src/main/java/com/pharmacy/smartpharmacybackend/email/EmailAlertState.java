
package com.pharmacy.smartpharmacybackend.email;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
    name = "email_alert_states",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_email_alert_medicine_type",
            columnNames = {"medicine_id", "alert_type"}
        )
    }
)
public class EmailAlertState {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "medicine_id", nullable = false)
    private Long medicineId;

    @Column(name = "alert_type", nullable = false, length = 30)
    private String alertType;

    @Column(name = "expiry_date")
    private LocalDate expiryDate;

    @Column(name = "sent_at", nullable = false)
    private LocalDateTime sentAt;

    public EmailAlertState() {
    }

    public EmailAlertState(
            Long medicineId,
            String alertType,
            LocalDate expiryDate,
            LocalDateTime sentAt) {

        this.medicineId = medicineId;
        this.alertType = alertType;
        this.expiryDate = expiryDate;
        this.sentAt = sentAt;
    }

    public Long getId() {
        return id;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public String getAlertType() {
        return alertType;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }

    public void setSentAt(LocalDateTime sentAt) {
        this.sentAt = sentAt;
    }
}
