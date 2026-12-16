
package com.pharmacy.smartpharmacybackend.alert;

import com.pharmacy.smartpharmacybackend.MedicineRepository;
import com.pharmacy.smartpharmacybackend.Medicine;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
@CrossOrigin(origins = "http://localhost:5173")
public class AlertController {

    private final MedicineRepository medicineRepository;

    public AlertController(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAlerts() {

        List<Map<String, Object>> alerts = new ArrayList<>();

        LocalDate today = LocalDate.now();
        LocalDate next30Days = today.plusDays(30);

        List<Medicine> medicines = medicineRepository.findAll();

        for (Medicine medicine : medicines) {

            // Low Stock Alert
            if (medicine.getQuantity() <= 20) {

                Map<String, Object> alert = new LinkedHashMap<>();

                alert.put("type", "LOW_STOCK");
                alert.put("medicineName", medicine.getMedicineName());
                alert.put("message",
                        medicine.getMedicineName() + " has low stock.");
                alert.put("quantity", medicine.getQuantity());

                alerts.add(alert);
            }

            // Expiry Alert
            if (medicine.getExpiryDate() != null) {

                LocalDate expiryDate = medicine.getExpiryDate();

                if (expiryDate.isBefore(today)) {

                    Map<String, Object> alert = new LinkedHashMap<>();

                    alert.put("type", "EXPIRED");
                    alert.put("medicineName", medicine.getMedicineName());
                    alert.put("message",
                            medicine.getMedicineName() + " has expired.");
                    alert.put("expiryDate", expiryDate.toString());

                    alerts.add(alert);

                } else if (!expiryDate.isAfter(next30Days)) {

                    Map<String, Object> alert = new LinkedHashMap<>();

                    alert.put("type", "EXPIRING_SOON");
                    alert.put("medicineName", medicine.getMedicineName());
                    alert.put("message",
                            medicine.getMedicineName() + " is expiring soon.");
                    alert.put("expiryDate", expiryDate.toString());

                    alerts.add(alert);
                }
            }
        }

        return ResponseEntity.ok(alerts);
    }
}

