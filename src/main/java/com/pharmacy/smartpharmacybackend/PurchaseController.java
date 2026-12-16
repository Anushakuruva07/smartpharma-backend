
package com.pharmacy.smartpharmacybackend;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/purchases")
@CrossOrigin(origins = "http://localhost:5173")
public class PurchaseController {

    private final PurchaseRepository purchaseRepository;
    private final MedicineRepository medicineRepository;

    public PurchaseController(
            PurchaseRepository purchaseRepository,
            MedicineRepository medicineRepository) {
        this.purchaseRepository = purchaseRepository;
        this.medicineRepository = medicineRepository;
    }

    @GetMapping
    public List<Purchase> getAllPurchases() {
        return purchaseRepository.findAll();
    }

    @PostMapping
    @Transactional
    public Purchase addPurchase(@RequestBody Purchase purchase) {

        validateQuantity(purchase.getQuantity());

        Medicine medicine = getMedicine(purchase.getMedicineId());

        adjustStock(medicine, purchase.getQuantity());

        return purchaseRepository.save(purchase);
    }

    @GetMapping("/{id}")
    public Purchase getPurchaseById(@PathVariable Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase not found"));
    }

    @PutMapping("/{id}")
    @Transactional
    public Purchase updatePurchase(
            @PathVariable Long id,
            @RequestBody Purchase updatedPurchase) {

        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase not found"));

        validateQuantity(updatedPurchase.getQuantity());

        Medicine oldMedicine = getMedicine(purchase.getMedicineId());
        Medicine newMedicine = getMedicine(updatedPurchase.getMedicineId());

        if (oldMedicine.getId().equals(newMedicine.getId())) {

            int difference =
                    updatedPurchase.getQuantity() - purchase.getQuantity();

            adjustStock(newMedicine, difference);

        } else {

            adjustStock(oldMedicine, -purchase.getQuantity());
            adjustStock(newMedicine, updatedPurchase.getQuantity());
        }

        purchase.setSupplierId(updatedPurchase.getSupplierId());
        purchase.setSupplierName(updatedPurchase.getSupplierName());
        purchase.setMedicineId(updatedPurchase.getMedicineId());
        purchase.setMedicineName(updatedPurchase.getMedicineName());
        purchase.setInvoiceNumber(updatedPurchase.getInvoiceNumber());
        purchase.setPurchaseDate(updatedPurchase.getPurchaseDate());
        purchase.setQuantity(updatedPurchase.getQuantity());
        purchase.setUnitPrice(updatedPurchase.getUnitPrice());
        purchase.setTotalAmount(updatedPurchase.getTotalAmount());

        return purchaseRepository.save(purchase);
    }

    @DeleteMapping("/{id}")
    @Transactional
    public String deletePurchase(@PathVariable Long id) {

        Purchase purchase = purchaseRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Purchase not found"));

        Medicine medicine = getMedicine(purchase.getMedicineId());

        adjustStock(medicine, -purchase.getQuantity());

        purchaseRepository.delete(purchase);

        return "Purchase deleted and medicine stock updated successfully";
    }

    private Medicine getMedicine(Long medicineId) {

        return medicineRepository.findById(medicineId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Medicine not found"));
    }

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Purchase quantity must be greater than zero");
        }
    }

    private void adjustStock(Medicine medicine, int change) {

        int newStock = medicine.getQuantity() + change;

        if (newStock < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Insufficient stock");
        }

        medicine.setQuantity(newStock);
        medicineRepository.save(medicine);
    }
}
