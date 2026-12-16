
package com.pharmacy.smartpharmacybackend;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "purchases")
@Data
public class Purchase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long supplierId;

    private String supplierName;

    private Long medicineId;

    private String medicineName;

    private String invoiceNumber;

    private LocalDate purchaseDate;

    private Integer quantity;

    private Double unitPrice;

    private Double totalAmount;
}

