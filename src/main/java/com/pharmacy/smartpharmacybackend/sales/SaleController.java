
package com.pharmacy.smartpharmacybackend.sales;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
@CrossOrigin(origins = "http://localhost:5173")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    // Create a new draft bill
    @PostMapping("/drafts")
    public ResponseEntity<Sale> createDraft(@RequestBody SaleRequest request) {

        Sale sale = saleService.createDraft(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(sale);
    }

    // Get all bills
    @GetMapping
    public ResponseEntity<List<Sale>> getAllSales() {

        return ResponseEntity.ok(saleService.getAllSales());
    }

    // Get bill by ID
    @GetMapping("/{id}")
    public ResponseEntity<Sale> getSaleById(@PathVariable Long id) {

        return ResponseEntity.ok(saleService.getSaleById(id));
    }

    // Complete a draft bill
    @PostMapping("/{id}/complete")
    public ResponseEntity<Sale> completeSale(@PathVariable Long id) {

        return ResponseEntity.ok(saleService.completeSale(id));
    }
}

