
package com.pharmacy.smartpharmacybackend.email;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface EmailAlertStateRepository
        extends JpaRepository<EmailAlertState, Long> {

    boolean existsByMedicineIdAndAlertType(
            Long medicineId,
            String alertType);

    Optional<EmailAlertState> findByMedicineIdAndAlertType(
            Long medicineId,
            String alertType);

    void deleteByMedicineIdAndAlertType(
            Long medicineId,
            String alertType);
}

