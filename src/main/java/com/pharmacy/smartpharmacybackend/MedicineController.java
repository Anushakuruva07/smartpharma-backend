
package com.pharmacy.smartpharmacybackend;

import java.util.List;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/medicines")
@CrossOrigin(origins = "http://localhost:5173")
public class MedicineController {

    private final MedicineRepository medicineRepository;

    public MedicineController(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    // Get all medicines
    @GetMapping
    public List<Medicine> getAllMedicines() {
        return medicineRepository.findAll();
    }

    // Add a new medicine
    @PostMapping
    public Medicine addMedicine(@RequestBody Medicine medicine) {
        return medicineRepository.save(medicine);
    }

    // Get medicine by ID
    @GetMapping("/{id}")
    public Medicine getMedicineById(@PathVariable Long id) {
        return medicineRepository.findById(id).orElse(null);
    }

    // Update medicine
    @PutMapping("/{id}")
    public Medicine updateMedicine(@PathVariable Long id,
                                   @RequestBody Medicine updatedMedicine) {

        return medicineRepository.findById(id).map(medicine -> {

            medicine.setMedicineName(updatedMedicine.getMedicineName());
            medicine.setCategory(updatedMedicine.getCategory());
            medicine.setBatchNumber(updatedMedicine.getBatchNumber());
            medicine.setQuantity(updatedMedicine.getQuantity());
            medicine.setPrice(updatedMedicine.getPrice());
            medicine.setManufacturingDate(updatedMedicine.getManufacturingDate());
            medicine.setExpiryDate(updatedMedicine.getExpiryDate());

            return medicineRepository.save(medicine);

        }).orElse(null);
    }

    // Delete medicine
    @DeleteMapping("/{id}")
    public String deleteMedicine(@PathVariable Long id) {

        if (medicineRepository.existsById(id)) {
            medicineRepository.deleteById(id);
            return "Medicine deleted successfully";
        }

        return "Medicine not found";
    }
}

