package com.company.procurepulse.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.company.procurepulse.config.HibernateUtil;
import com.company.procurepulse.dao.AuditLogDao;
import com.company.procurepulse.dao.InvoiceDao;
import com.company.procurepulse.dao.PaymentDao;
import com.company.procurepulse.entity.AuditLog;
import com.company.procurepulse.entity.Invoice;
import com.company.procurepulse.entity.Payment;

public class PaymentService {

    private final PaymentDao paymentDao = new PaymentDao();
    private final InvoiceDao invoiceDao = new InvoiceDao();
    private final AuditLogDao auditDao = new AuditLogDao();

    /* =====================================================
       UC8 – Record Payment
       ===================================================== */

    public void recordPayment(
            String invoiceNo,
            BigDecimal paidAmount,
            String mode,
            String referenceNo,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            // Load invoice
            Invoice invoice = invoiceDao.findByInvoiceNo(session, invoiceNo);
            if (invoice == null) {
                throw new RuntimeException("Invoice not found");
            }

            // Allowed states
            if (!invoice.getStatus().equals("APPROVED")
                    && !invoice.getStatus().equals("OVERDUE")
                    && !invoice.getStatus().equals("PARTIALLY_PAID")) {
                throw new RuntimeException("Invoice not eligible for payment");
            }

            // Create payment
            Payment payment = new Payment(
                    invoice.getId(),
                    paidAmount,
                    mode,
                    referenceNo
            );
            paymentDao.save(session, payment);

            // Calculate total paid so far
            BigDecimal totalPaid =
                    paymentDao.totalPaidForInvoice(session, invoice.getId());

            BigDecimal invoiceTotal =
                    invoice.getAmount().add(invoice.getTaxAmount());

            // Update invoice status
            if (totalPaid.compareTo(invoiceTotal) >= 0) {
                invoice.setStatus("PAID");
            } else {
                invoice.setStatus("PARTIALLY_PAID");
            }

            invoiceDao.update(session, invoice);

            // Audit
            auditDao.save(session,
                    new AuditLog(
                            "Invoice",
                            invoice.getId(),
                            "PAYMENT_RECORDED",
                            actor,
                            "Paid " + paidAmount + " via " + mode
                    ));

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}