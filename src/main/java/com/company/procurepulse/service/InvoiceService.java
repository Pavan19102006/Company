package com.company.procurepulse.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.company.procurepulse.config.HibernateUtil;
import com.company.procurepulse.dao.AuditLogDao;
import com.company.procurepulse.dao.InvoiceDao;
import com.company.procurepulse.dao.InvoiceLineDao;
import com.company.procurepulse.dao.VendorDao;
import com.company.procurepulse.entity.AuditLog;
import com.company.procurepulse.entity.Invoice;
import com.company.procurepulse.entity.InvoiceLine;
import com.company.procurepulse.entity.Vendor;

public class InvoiceService {

    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final InvoiceLineDao lineDao = new InvoiceLineDao();
    private final VendorDao vendorDao = new VendorDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    /* =====================================================
       UC4 – Create Invoice Draft
       ===================================================== */

    public Long createInvoiceDraft(
            Invoice invoice,
            List<InvoiceLine> lines,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // Validate vendor is ACTIVE
            Vendor vendor = vendorDao.findById(session, invoice.getVendorId());
            if (vendor == null || !"ACTIVE".equals(vendor.getStatus())) {
                throw new RuntimeException("Vendor not active");
            }

            // Calculate totals
            BigDecimal amount = BigDecimal.ZERO;
            for (InvoiceLine l : lines) {
                amount = amount.add(l.getLineTotal());
            }

            invoice.setAmount(amount);
            invoice.setStatus("DRAFT");

            invoiceDao.save(session, invoice);

            // Save lines
            for (InvoiceLine l : lines) {
                l.setInvoiceId(invoice.getId());
                lineDao.save(session, l);
            }

            auditDao.save(session,
                    new AuditLog(
                            "Invoice",
                            invoice.getId(),
                            "INVOICE_DRAFT_CREATED",
                            actor,
                            "Draft created"
                    ));

            tx.commit();
            return invoice.getId();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC5 – Edit Invoice Draft
       ===================================================== */

    public void editInvoiceDraft(
            String invoiceNo,
            List<InvoiceLine> newLines,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Invoice invoice = invoiceDao.findByInvoiceNo(session, invoiceNo);
            if (invoice == null) {
                throw new RuntimeException("Invoice not found");
            }

            if (!"DRAFT".equals(invoice.getStatus())) {
                throw new RuntimeException("Only DRAFT invoices can be edited");
            }

            // Delete old lines
            lineDao.deleteByInvoiceId(session, invoice.getId());

            // Recalculate totals
            BigDecimal total = BigDecimal.ZERO;
            for (InvoiceLine l : newLines) {
                l.setInvoiceId(invoice.getId());
                total = total.add(l.getLineTotal());
                lineDao.save(session, l);
            }

            invoice.setAmount(total);
            invoiceDao.update(session, invoice);

            auditDao.save(session,
                    new AuditLog(
                            "Invoice",
                            invoice.getId(),
                            "INVOICE_DRAFT_UPDATED",
                            actor,
                            "Draft updated"
                    ));

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC6 – Submit Invoice
       ===================================================== */

    public void submitInvoice(String invoiceNo, String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Invoice invoice = invoiceDao.findByInvoiceNo(session, invoiceNo);
            if (invoice == null) {
                throw new RuntimeException("Invoice not found");
            }

            if (!"DRAFT".equals(invoice.getStatus())) {
                throw new RuntimeException("Only DRAFT invoices can be submitted");
            }

            invoice.setStatus("SUBMITTED");
            invoice.setSubmittedOn(LocalDateTime.now());

            invoiceDao.update(session, invoice);

            auditDao.save(session,
                    new AuditLog(
                            "Invoice",
                            invoice.getId(),
                            "INVOICE_SUBMITTED",
                            actor,
                            "Invoice submitted"
                    ));

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC7 – Approve / Reject Invoice
       ===================================================== */

    public void approveOrRejectInvoice(
            String invoiceNo,
            boolean approve,
            String reason,
            Long approverId,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Invoice invoice = invoiceDao.findByInvoiceNo(session, invoiceNo);
            if (invoice == null) {
                throw new RuntimeException("Invoice not found");
            }

            if (!"SUBMITTED".equals(invoice.getStatus())) {
                throw new RuntimeException("Invoice not in SUBMITTED state");
            }

            if (approve) {
                invoice.setStatus("APPROVED");
                invoice.setApprovedBy(approverId);
                invoice.setApprovedOn(LocalDateTime.now());

                auditDao.save(session,
                        new AuditLog(
                                "Invoice",
                                invoice.getId(),
                                "INVOICE_APPROVED",
                                actor,
                                "Approved"
                        ));
            } else {
                invoice.setStatus("REJECTED");
                invoice.setRejectReason(reason);

                auditDao.save(session,
                        new AuditLog(
                                "Invoice",
                                invoice.getId(),
                                "INVOICE_REJECTED",
                                actor,
                                reason
                        ));
            }

            invoiceDao.update(session, invoice);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC9 – Cancel Invoice (Soft Delete)
       ===================================================== */

    public void cancelInvoice(String invoiceNo, String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            Invoice invoice = invoiceDao.findByInvoiceNo(session, invoiceNo);
            if (invoice == null) {
                throw new RuntimeException("Invoice not found");
            }

            if ("PAID".equals(invoice.getStatus())) {
                throw new RuntimeException("Paid invoice cannot be cancelled");
            }

            invoice.setStatus("CANCELLED");
            invoiceDao.update(session, invoice);

            auditDao.save(session,
                    new AuditLog(
                            "Invoice",
                            invoice.getId(),
                            "INVOICE_CANCELLED",
                            actor,
                            "Cancelled by user"
                    ));

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}