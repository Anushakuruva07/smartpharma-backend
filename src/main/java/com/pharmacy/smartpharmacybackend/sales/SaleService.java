////
////package com.pharmacy.smartpharmacybackend.sales;
////
////import java.math.BigDecimal;
////import java.time.LocalDateTime;
////import java.util.List;
////import java.util.UUID;
////
////import org.springframework.stereotype.Service;
////import org.springframework.transaction.annotation.Transactional;
////
////import com.pharmacy.smartpharmacybackend.Medicine;
////import com.pharmacy.smartpharmacybackend.MedicineRepository;
////
////import jakarta.persistence.EntityManager;
////import jakarta.persistence.LockModeType;
////
////import org.springframework.security.core.context.SecurityContextHolder;
////
////@Service
////public class SaleService {
////
////    private final SaleRepository saleRepository;
////    private final SaleItemRepository saleItemRepository;
////    private final MedicineRepository medicineRepository;
////    private final EntityManager entityManager;
////
////    public SaleService(
////            SaleRepository saleRepository,
////            SaleItemRepository saleItemRepository,
////            MedicineRepository medicineRepository,
////            EntityManager entityManager) {
////
////        this.saleRepository = saleRepository;
////        this.saleItemRepository = saleItemRepository;
////        this.medicineRepository = medicineRepository;
////        this.entityManager = entityManager;
////    }
////
////    @Transactional
////    public Sale createDraft(SaleRequest request) {
////
////        if (request.getItems() == null || request.getItems().isEmpty()) {
////            throw new RuntimeException("At least one medicine is required.");
////        }
////
////        Sale sale = new Sale();
////
////        sale.setBillNumber("BILL-" +
////                UUID.randomUUID().toString().substring(0, 8).toUpperCase());
////
////        sale.setBillDate(LocalDateTime.now());
////        sale.setCustomerName(request.getCustomerName());
////        sale.setCustomerPhone(request.getCustomerPhone());
////        sale.setPaymentMode(request.getPaymentMode());
////
////        sale.setStatus("DRAFT");
////
////        String username = SecurityContextHolder
////                .getContext()
////                .getAuthentication()
////                .getName();
////
////        sale.setCreatedBy(username);
////
////        double totalAmount = 0;
////
////        Sale savedSale = saleRepository.save(sale);
////
////        for (SaleItemRequest itemRequest : request.getItems()) {
////
////            if (itemRequest.getMedicineId() == null ||
////                    itemRequest.getQuantity() == null ||
////                    itemRequest.getQuantity() <= 0) {
////
////                throw new RuntimeException("Invalid medicine or quantity.");
////            }
////
////            Medicine medicine = medicineRepository
////                    .findById(itemRequest.getMedicineId())
////                    .orElseThrow(() ->
////                            new RuntimeException("Medicine not found."));
////
////            if (medicine.getExpiryDate() != null &&
////                    medicine.getExpiryDate().isBefore(java.time.LocalDate.now())) {
////
////                throw new RuntimeException(
////                        medicine.getMedicineName() + " is expired.");
////            }
////
////            if (medicine.getQuantity() < itemRequest.getQuantity()) {
////                throw new RuntimeException(
////                        "Insufficient stock for " + medicine.getMedicineName());
////            }
////
////            double unitPrice = medicine.getPrice();
////
////            double itemTotal = BigDecimal.valueOf(unitPrice)
////                    .multiply(BigDecimal.valueOf(itemRequest.getQuantity()))
////                    .doubleValue();
////
////            SaleItem saleItem = new SaleItem();
////
////            saleItem.setSale(savedSale);
////            saleItem.setMedicineId(medicine.getId());
////            saleItem.setMedicineName(medicine.getMedicineName());
////            saleItem.setQuantity(itemRequest.getQuantity());
////            saleItem.setUnitPrice(unitPrice);
////            saleItem.setTotalPrice(itemTotal);
////
////            saleItemRepository.save(saleItem);
////
////            totalAmount += itemTotal;
////        }
////
////        double discount = request.getDiscount() == null
////                ? 0.0
////                : request.getDiscount();
////
////        if (discount < 0 || discount > totalAmount) {
////            throw new RuntimeException("Invalid discount amount.");
////        }
////
////        savedSale.setTotalAmount(totalAmount);
////        savedSale.setDiscount(discount);
////        savedSale.setGrandTotal(totalAmount - discount);
////
////        return saleRepository.save(savedSale);
////    }
////
////    @Transactional
////    public Sale completeSale(Long saleId) {
////
////        Sale sale = saleRepository.findById(saleId)
////                .orElseThrow(() ->
////                        new RuntimeException("Sale not found."));
////
////        if (!"DRAFT".equals(sale.getStatus())) {
////            throw new RuntimeException("Only draft bills can be completed.");
////        }
////
////        List<SaleItem> items = saleItemRepository.findAll()
////                .stream()
////                .filter(item -> item.getSale().getId().equals(saleId))
////                .toList();
////
////        if (items.isEmpty()) {
////            throw new RuntimeException("Bill has no medicine items.");
////        }
////
////        for (SaleItem item : items) {
////
////            Medicine medicine = entityManager.find(
////                    Medicine.class,
////                    item.getMedicineId(),
////                    LockModeType.PESSIMISTIC_WRITE);
////
////            if (medicine == null) {
////                throw new RuntimeException(
////                        "Medicine not found: " + item.getMedicineName());
////            }
////
////            if (medicine.getExpiryDate() != null &&
////                    medicine.getExpiryDate().isBefore(java.time.LocalDate.now())) {
////
////                throw new RuntimeException(
////                        item.getMedicineName() + " is expired.");
////            }
////
////            if (medicine.getQuantity() < item.getQuantity()) {
////                throw new RuntimeException(
////                        "Insufficient stock for " + item.getMedicineName());
////            }
////
////            medicine.setQuantity(
////                    medicine.getQuantity() - item.getQuantity());
////
////            medicineRepository.save(medicine);
////        }
////
////        String username = SecurityContextHolder
////                .getContext()
////                .getAuthentication()
////                .getName();
////
////        sale.setVerifiedBy(username);
////        sale.setStatus("COMPLETED");
////
////        return saleRepository.save(sale);
////    }
////
////    public List<Sale> getAllSales() {
////        return saleRepository.findAll();
////    }
////
////    public Sale getSaleById(Long saleId) {
////        return saleRepository.findById(saleId)
////                .orElseThrow(() ->
////                        new RuntimeException("Sale not found."));
////    }
////}
////
//
//package com.pharmacy.smartpharmacybackend.sales;
//
//import java.math.BigDecimal;
//import java.time.LocalDate;
//import java.time.LocalDateTime;
//import java.util.List;
//import java.util.UUID;
//
//import org.springframework.security.access.AccessDeniedException;
//import org.springframework.security.core.Authentication;
//import org.springframework.security.core.GrantedAuthority;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import com.pharmacy.smartpharmacybackend.Medicine;
//import com.pharmacy.smartpharmacybackend.MedicineRepository;
//
//import jakarta.persistence.EntityManager;
//import jakarta.persistence.LockModeType;
//
//@Service
//public class SaleService {
//
//    private final SaleRepository saleRepository;
//    private final SaleItemRepository saleItemRepository;
//    private final MedicineRepository medicineRepository;
//    private final EntityManager entityManager;
//
//    public SaleService(
//            SaleRepository saleRepository,
//            SaleItemRepository saleItemRepository,
//            MedicineRepository medicineRepository,
//            EntityManager entityManager) {
//
//        this.saleRepository = saleRepository;
//        this.saleItemRepository = saleItemRepository;
//        this.medicineRepository = medicineRepository;
//        this.entityManager = entityManager;
//    }
//
//    // CREATE DRAFT BILL
//    @Transactional
//    public Sale createDraft(SaleRequest request) {
//
//        Authentication authentication = getCurrentUser();
//
//        if (request.getItems() == null || request.getItems().isEmpty()) {
//            throw new RuntimeException(
//                    "At least one medicine is required.");
//        }
//
//        Sale sale = new Sale();
//
//        sale.setBillNumber("BILL-" +
//                UUID.randomUUID().toString()
//                        .substring(0, 8).toUpperCase());
//
//        sale.setBillDate(LocalDateTime.now());
//        sale.setCustomerName(request.getCustomerName());
//        sale.setCustomerPhone(request.getCustomerPhone());
//        sale.setPaymentMode(request.getPaymentMode());
//        sale.setStatus("DRAFT");
//        sale.setCreatedBy(authentication.getName());
//
//        double totalAmount = 0;
//
//        Sale savedSale = saleRepository.save(sale);
//
//        for (SaleItemRequest itemRequest : request.getItems()) {
//
//            if (itemRequest.getMedicineId() == null ||
//                    itemRequest.getQuantity() == null ||
//                    itemRequest.getQuantity() <= 0) {
//
//                throw new RuntimeException(
//                        "Invalid medicine or quantity.");
//            }
//
//            Medicine medicine = medicineRepository
//                    .findById(itemRequest.getMedicineId())
//                    .orElseThrow(() ->
//                            new RuntimeException("Medicine not found."));
//
//            if (medicine.getExpiryDate() != null &&
//                    medicine.getExpiryDate().isBefore(LocalDate.now())) {
//
//                throw new RuntimeException(
//                        medicine.getMedicineName() + " is expired.");
//            }
//
//            if (medicine.getQuantity() < itemRequest.getQuantity()) {
//                throw new RuntimeException(
//                        "Insufficient stock for "
//                                + medicine.getMedicineName());
//            }
//
//            double unitPrice = medicine.getPrice();
//
//            double itemTotal = BigDecimal.valueOf(unitPrice)
//                    .multiply(BigDecimal.valueOf(
//                            itemRequest.getQuantity()))
//                    .doubleValue();
//
//            SaleItem saleItem = new SaleItem();
//
//            saleItem.setSale(savedSale);
//            saleItem.setMedicineId(medicine.getId());
//            saleItem.setMedicineName(medicine.getMedicineName());
//            saleItem.setQuantity(itemRequest.getQuantity());
//            saleItem.setUnitPrice(unitPrice);
//            saleItem.setTotalPrice(itemTotal);
//
//            saleItemRepository.save(saleItem);
//
//            totalAmount += itemTotal;
//        }
//
//        double discount = request.getDiscount() == null
//                ? 0.0
//                : request.getDiscount();
//
//        if (!Double.isFinite(discount) ||
//                discount < 0 ||
//                discount > totalAmount) {
//
//            throw new RuntimeException(
//                    "Invalid discount amount.");
//        }
//
//        savedSale.setTotalAmount(totalAmount);
//        savedSale.setDiscount(discount);
//        savedSale.setGrandTotal(totalAmount - discount);
//
//        return saleRepository.save(savedSale);
//    }
//
//    // COMPLETE BILL
//    @Transactional
//    public Sale completeSale(Long saleId) {
//
//        requirePharmacistOrAdmin();
//
//        Sale sale = saleRepository.findById(saleId)
//                .orElseThrow(() ->
//                        new RuntimeException("Sale not found."));
//
//        if (!"DRAFT".equals(sale.getStatus())) {
//            throw new RuntimeException(
//                    "Only draft bills can be completed.");
//        }
//
//        List<SaleItem> items = saleItemRepository.findAll()
//                .stream()
//                .filter(item ->
//                        item.getSale().getId().equals(saleId))
//                .toList();
//
//        if (items.isEmpty()) {
//            throw new RuntimeException(
//                    "Bill has no medicine items.");
//        }
//
//        for (SaleItem item : items) {
//
//            Medicine medicine = entityManager.find(
//                    Medicine.class,
//                    item.getMedicineId(),
//                    LockModeType.PESSIMISTIC_WRITE);
//
//            if (medicine == null) {
//                throw new RuntimeException(
//                        "Medicine not found: "
//                                + item.getMedicineName());
//            }
//
//            if (medicine.getExpiryDate() != null &&
//                    medicine.getExpiryDate().isBefore(LocalDate.now())) {
//
//                throw new RuntimeException(
//                        item.getMedicineName() + " is expired.");
//            }
//
//            if (medicine.getQuantity() < item.getQuantity()) {
//                throw new RuntimeException(
//                        "Insufficient stock for "
//                                + item.getMedicineName());
//            }
//
//            medicine.setQuantity(
//                    medicine.getQuantity() - item.getQuantity());
//
//            medicineRepository.save(medicine);
//        }
//
//        String username = getCurrentUser().getName();
//
//        sale.setVerifiedBy(username);
//        sale.setStatus("COMPLETED");
//
//        return saleRepository.save(sale);
//    }
//
//    // GET SALES BASED ON ROLE
//    @Transactional(readOnly = true)
//    public List<Sale> getAllSales() {
//
//        Authentication authentication = getCurrentUser();
//
//        if (hasRole(authentication, "ADMIN") ||
//                hasRole(authentication, "PHARMACIST")) {
//
//            return saleRepository.findAll();
//        }
//
//        return saleRepository.findAll()
//                .stream()
//                .filter(sale -> authentication.getName()
//                        .equalsIgnoreCase(sale.getCreatedBy()))
//                .toList();
//    }
//
//    // GET BILL BY ID
//    @Transactional(readOnly = true)
//    public Sale getSaleById(Long saleId) {
//
//        Authentication authentication = getCurrentUser();
//
//        Sale sale = saleRepository.findById(saleId)
//                .orElseThrow(() ->
//                        new RuntimeException("Sale not found."));
//
//        boolean adminOrPharmacist =
//                hasRole(authentication, "ADMIN") ||
//                hasRole(authentication, "PHARMACIST");
//
//        boolean ownBill = authentication.getName()
//                .equalsIgnoreCase(sale.getCreatedBy());
//
//        if (!adminOrPharmacist && !ownBill) {
//            throw new AccessDeniedException(
//                    "You cannot view this bill.");
//        }
//
//        return sale;
//    }
//
//    // GET CURRENT LOGGED-IN USER
//    private Authentication getCurrentUser() {
//
//        Authentication authentication =
//                SecurityContextHolder.getContext()
//                        .getAuthentication();
//
//        if (authentication == null ||
//                !authentication.isAuthenticated()) {
//
//            throw new AccessDeniedException(
//                    "User authentication required.");
//        }
//
//        return authentication;
//    }
//
//    // CHECK USER ROLE
//    private boolean hasRole(
//            Authentication authentication,
//            String role) {
//
//        return authentication.getAuthorities()
//                .stream()
//                .map(GrantedAuthority::getAuthority)
//                .anyMatch(authority ->
//                        authority.equals("ROLE_" + role));
//    }
//
//    // ONLY ADMIN AND PHARMACIST CAN COMPLETE BILLS
//    private void requirePharmacistOrAdmin() {
//
//        Authentication authentication = getCurrentUser();
//
//        if (!hasRole(authentication, "ADMIN") &&
//                !hasRole(authentication, "PHARMACIST")) {
//
//            throw new AccessDeniedException(
//                    "Only Admin or Pharmacist can complete bills.");
//        }
//    }
//}

package com.pharmacy.smartpharmacybackend.sales;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pharmacy.smartpharmacybackend.Medicine;
import com.pharmacy.smartpharmacybackend.MedicineRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final SaleItemRepository saleItemRepository;
    private final MedicineRepository medicineRepository;
    private final EntityManager entityManager;

    public SaleService(
            SaleRepository saleRepository,
            SaleItemRepository saleItemRepository,
            MedicineRepository medicineRepository,
            EntityManager entityManager) {

        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.medicineRepository = medicineRepository;
        this.entityManager = entityManager;
    }

    // CREATE DRAFT BILL
    @Transactional
    public Sale createDraft(SaleRequest request) {

        Authentication authentication = getCurrentUser();

        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new RuntimeException(
                    "At least one medicine is required.");
        }

        Sale sale = new Sale();

        sale.setBillNumber("BILL-" +
                UUID.randomUUID().toString()
                        .substring(0, 8).toUpperCase());

        sale.setBillDate(LocalDateTime.now());
        sale.setCustomerName(request.getCustomerName());
        sale.setCustomerPhone(request.getCustomerPhone());
        sale.setPaymentMode(request.getPaymentMode());
        sale.setStatus("DRAFT");
        sale.setCreatedBy(authentication.getName());

        double totalAmount = 0;

        Sale savedSale = saleRepository.save(sale);

        for (SaleItemRequest itemRequest : request.getItems()) {

            if (itemRequest.getMedicineId() == null ||
                    itemRequest.getQuantity() == null ||
                    itemRequest.getQuantity() <= 0) {

                throw new RuntimeException(
                        "Invalid medicine or quantity.");
            }

            Medicine medicine = medicineRepository
                    .findById(itemRequest.getMedicineId())
                    .orElseThrow(() ->
                            new RuntimeException("Medicine not found."));

            if (medicine.getExpiryDate() != null &&
                    medicine.getExpiryDate().isBefore(LocalDate.now())) {

                throw new RuntimeException(
                        medicine.getMedicineName() + " is expired.");
            }

            if (medicine.getQuantity() < itemRequest.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for "
                                + medicine.getMedicineName());
            }

            double unitPrice = medicine.getPrice();

            double itemTotal = BigDecimal.valueOf(unitPrice)
                    .multiply(BigDecimal.valueOf(
                            itemRequest.getQuantity()))
                    .doubleValue();

            SaleItem saleItem = new SaleItem();

            saleItem.setSale(savedSale);
            saleItem.setMedicineId(medicine.getId());
            saleItem.setMedicineName(medicine.getMedicineName());
            saleItem.setQuantity(itemRequest.getQuantity());
            saleItem.setUnitPrice(unitPrice);
            saleItem.setTotalPrice(itemTotal);

            saleItemRepository.save(saleItem);

            totalAmount += itemTotal;
        }

        double discount = request.getDiscount() == null
                ? 0.0
                : request.getDiscount();

        if (!Double.isFinite(discount) ||
                discount < 0 ||
                discount > totalAmount) {

            throw new RuntimeException(
                    "Invalid discount amount.");
        }

        savedSale.setTotalAmount(totalAmount);
        savedSale.setDiscount(discount);
        savedSale.setGrandTotal(totalAmount - discount);

        return saleRepository.save(savedSale);
    }

    // COMPLETE BILL
    @Transactional
    public Sale completeSale(Long saleId) {

        requirePharmacistOrAdmin();

        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() ->
                        new RuntimeException("Sale not found."));

        if (!"DRAFT".equals(sale.getStatus())) {
            throw new RuntimeException(
                    "Only draft bills can be completed.");
        }

        List<SaleItem> items = saleItemRepository.findAll()
                .stream()
                .filter(item ->
                        item.getSale().getId().equals(saleId))
                .toList();

        if (items.isEmpty()) {
            throw new RuntimeException(
                    "Bill has no medicine items.");
        }

        for (SaleItem item : items) {

            Medicine medicine = entityManager.find(
                    Medicine.class,
                    item.getMedicineId(),
                    LockModeType.PESSIMISTIC_WRITE);

            if (medicine == null) {
                throw new RuntimeException(
                        "Medicine not found: "
                                + item.getMedicineName());
            }

            if (medicine.getExpiryDate() != null &&
                    medicine.getExpiryDate().isBefore(LocalDate.now())) {

                throw new RuntimeException(
                        item.getMedicineName() + " is expired.");
            }

            if (medicine.getQuantity() < item.getQuantity()) {
                throw new RuntimeException(
                        "Insufficient stock for "
                                + item.getMedicineName());
            }

            medicine.setQuantity(
                    medicine.getQuantity() - item.getQuantity());

            medicineRepository.save(medicine);
        }

        String username = getCurrentUser().getName();

        sale.setVerifiedBy(username);
        sale.setStatus("COMPLETED");

        return saleRepository.save(sale);
    }

    // GET SALES BASED ON ROLE
    @Transactional(readOnly = true)
    public List<Sale> getAllSales() {

        Authentication authentication = getCurrentUser();

        if (hasRole(authentication, "ADMIN") ||
                hasRole(authentication, "PHARMACIST")) {

            return saleRepository.findAll();
        }

        // Staff can see only their own draft bills
        return saleRepository.findAll()
                .stream()
                .filter(sale ->
                        authentication.getName()
                                .equalsIgnoreCase(sale.getCreatedBy())
                        && "DRAFT".equals(sale.getStatus()))
                .toList();
    }

    // GET BILL BY ID
    @Transactional(readOnly = true)
    public Sale getSaleById(Long saleId) {

        Authentication authentication = getCurrentUser();

        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() ->
                        new RuntimeException("Sale not found."));

        boolean adminOrPharmacist =
                hasRole(authentication, "ADMIN") ||
                hasRole(authentication, "PHARMACIST");

        boolean ownDraftBill =
                authentication.getName()
                        .equalsIgnoreCase(sale.getCreatedBy())
                && "DRAFT".equals(sale.getStatus());

        if (!adminOrPharmacist && !ownDraftBill) {
            throw new AccessDeniedException(
                    "You can view only your own draft bills.");
        }

        return sale;
    }

    // GET CURRENT LOGGED-IN USER
    private Authentication getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext()
                        .getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "User authentication required.");
        }

        return authentication;
    }

    // CHECK USER ROLE
    private boolean hasRole(
            Authentication authentication,
            String role) {

        return authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(authority ->
                        authority.equals("ROLE_" + role));
    }

    // ONLY ADMIN AND PHARMACIST CAN COMPLETE BILLS
    private void requirePharmacistOrAdmin() {

        Authentication authentication = getCurrentUser();

        if (!hasRole(authentication, "ADMIN") &&
                !hasRole(authentication, "PHARMACIST")) {

            throw new AccessDeniedException(
                    "Only Admin or Pharmacist can complete bills.");
        }
    }
}
