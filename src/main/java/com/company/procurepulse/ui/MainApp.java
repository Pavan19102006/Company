package com.company.procurepulse.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import com.company.procurepulse.entity.Invoice;
import com.company.procurepulse.entity.InvoiceLine;
import com.company.procurepulse.entity.Vendor;
import com.company.procurepulse.service.InvoiceService;
import com.company.procurepulse.service.PaymentService;
import com.company.procurepulse.service.VendorService;

public class MainApp {

    private static final Scanner sc = new Scanner(System.in);

    private static final VendorService vendorService = new VendorService();
    private static final InvoiceService invoiceService = new InvoiceService();
    private static final PaymentService paymentService = new PaymentService();

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== PROCUREPULSE =====");
            System.out.println("1. Vendor Operations");
            System.out.println("2. Invoice Operations");
            System.out.println("3. Payment Operations");
            System.out.println("0. Exit");
            System.out.print("Choose: ");

            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    vendorMenu();
                    break;
                case 2:
                    invoiceMenu();
                    break;
                case 3:
                    paymentMenu();
                    break;
                case 0:
                    System.out.println("Exiting ProcurePulse...");
                    System.exit(0);
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    /* =========================
       VENDOR MENU
       ========================= */

    private static void vendorMenu() {
        System.out.println("\n--- Vendor Menu ---");
        System.out.println("1. Create Vendor");
        System.out.println("2. Update Vendor");
        System.out.println("3. Change Vendor Status");
        System.out.print("Choose: ");

        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1:
                createVendor();
                break;
            case 2:
                updateVendor();
                break;
            case 3:
                changeVendorStatus();
                break;
            default:
                System.out.println("Invalid choice");
        }
    }

    private static void createVendor() {
        System.out.print("Vendor Code: ");
        String code = sc.nextLine();
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("GSTIN: ");
        String gst = sc.nextLine();
        System.out.print("Email: ");
        String email = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();

        Vendor v = new Vendor(code, name, gst, email, phone, "ACTIVE");
        vendorService.createVendor(v, "ADMIN");

        System.out.println("Vendor created successfully");
    }

    private static void updateVendor() {
        System.out.print("Vendor Code: ");
        String code = sc.nextLine();
        System.out.print("New Email: ");
        String email = sc.nextLine();
        System.out.print("New Phone: ");
        String phone = sc.nextLine();
        System.out.print("New GSTIN: ");
        String gst = sc.nextLine();

        vendorService.updateVendor(code, email, phone, gst, "ADMIN");
        System.out.println("Vendor updated");
    }

    private static void changeVendorStatus() {
        System.out.print("Vendor Code: ");
        String code = sc.nextLine();
        System.out.print("New Status (ACTIVE/ON_HOLD/BLACKLISTED): ");
        String status = sc.nextLine();
        System.out.print("Reason: ");
        String reason = sc.nextLine();

        vendorService.changeVendorStatus(code, status, reason, "ADMIN");
        System.out.println("Vendor status changed");
    }

    /* =========================
       INVOICE MENU
       ========================= */

    private static void invoiceMenu() {
        System.out.println("\n--- Invoice Menu ---");
        System.out.println("1. Create Invoice Draft");
        System.out.println("2. Submit Invoice");
        System.out.println("3. Approve Invoice");
        System.out.println("4. Reject Invoice");
        System.out.println("5. Cancel Invoice");
        System.out.print("Choose: ");

        int ch = sc.nextInt();
        sc.nextLine();

        switch (ch) {
            case 1:
                createInvoiceDraft();
                break;
            case 2:
                submitInvoice();
                break;
            case 3:
                approveInvoice();
                break;
            case 4:
                rejectInvoice();
                break;
            case 5:
                cancelInvoice();
                break;
            default:
                System.out.println("Invalid choice");
        }
    }

    private static void createInvoiceDraft() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        System.out.print("Vendor ID: ");
        Long vendorId = sc.nextLong();
        sc.nextLine();

        Invoice invoice = new Invoice();
        invoice.setInvoiceNo(invNo);
        invoice.setVendorId(vendorId);
        invoice.setInvoiceDate(LocalDate.now());
        invoice.setDueDate(LocalDate.now().plusDays(30));

        List<InvoiceLine> lines = new ArrayList<>();

        System.out.print("No of line items: ");
        int n = sc.nextInt();
        sc.nextLine();

        for (int i = 1; i <= n; i++) {
            System.out.print("Item Name: ");
            String item = sc.nextLine();
            System.out.print("Qty: ");
            int qty = sc.nextInt();
            System.out.print("Unit Price: ");
            BigDecimal price = sc.nextBigDecimal();
            sc.nextLine();

            BigDecimal total = price.multiply(BigDecimal.valueOf(qty));
            lines.add(new InvoiceLine());
        }

        invoiceService.createInvoiceDraft(invoice, lines, "EMP-01");
        System.out.println("Invoice draft created");
    }

    private static void submitInvoice() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        invoiceService.submitInvoice(invNo, "EMP-01");
        System.out.println("Invoice submitted");
    }

    private static void approveInvoice() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        invoiceService.approveOrRejectInvoice(invNo, true, null, 1L, "FIN-01");
        System.out.println("Invoice approved");
    }

    private static void rejectInvoice() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        System.out.print("Reason: ");
        String reason = sc.nextLine();
        invoiceService.approveOrRejectInvoice(invNo, false, reason, 1L, "FIN-01");
        System.out.println("Invoice rejected");
    }

    private static void cancelInvoice() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        invoiceService.cancelInvoice(invNo, "EMP-01");
        System.out.println("Invoice cancelled");
    }

    /* =========================
       PAYMENT MENU
       ========================= */

    private static void paymentMenu() {
        System.out.print("Invoice No: ");
        String invNo = sc.nextLine();
        System.out.print("Paid Amount: ");
        BigDecimal amt = sc.nextBigDecimal();
        sc.nextLine();
        System.out.print("Mode (UPI/CASH/BANK): ");
        String mode = sc.nextLine();
        System.out.print("Reference No: ");
        String ref = sc.nextLine();

        paymentService.recordPayment(invNo, amt, mode, ref, "FIN-ACC-01");
        System.out.println("Payment recorded");
    }
}