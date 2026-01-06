package com.company.procurepulse.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Session;

import com.company.procurepulse.entity.Payment;

public class PaymentDao {

    /* =========================
       CREATE
       ========================= */

    public void save(Session session, Payment payment) {
        session.persist(payment);
    }

    /* =========================
       READ
       ========================= */

    // Find payments for an invoice
    public List<Payment> findByInvoiceId(Session session, Long invoiceId) {
        String hql = "from Payment p where p.invoiceId = :invId order by p.paidOn";
        return session.createQuery(hql, Payment.class)
                .setParameter("invId", invoiceId)
                .getResultList();
    }

    // Total paid amount for an invoice
    public BigDecimal totalPaidForInvoice(Session session, Long invoiceId) {
        String hql = "select coalesce(sum(p.paidAmount), 0) " +
                     "from Payment p where p.invoiceId = :invId";

        return session.createQuery(hql, BigDecimal.class)
                .setParameter("invId", invoiceId)
                .uniqueResult();
    }

    /* =========================
       DASHBOARD HQL
       ========================= */

    // Payment mode mix (count + sum)
    public List<Object[]> paymentModeMix(
            Session session, int year, int month) {

        String hql = "select p.mode, count(p), sum(p.paidAmount) " +
                     "from Payment p " +
                     "where year(p.paidOn)=:yy " +
                     "and month(p.paidOn)=:mm " +
                     "group by p.mode " +
                     "order by sum(p.paidAmount) desc";

        return session.createQuery(hql, Object[].class)
                .setParameter("yy", year)
                .setParameter("mm", month)
                .getResultList();
    }

    /* =========================
       UPDATE (RARE)
       ========================= */

    // Payments are usually immutable, but method exists if correction needed
    public void update(Session session, Payment payment) {
        session.merge(payment);
    }

    /* =========================
       UTILITY
       ========================= */

    // Find payments in date range (for reports)
    public List<Payment> findByDateRange(
            Session session,
            LocalDateTime from,
            LocalDateTime to) {

        String hql = "from Payment p " +
                     "where p.paidOn between :from and :to " +
                     "order by p.paidOn";

        return session.createQuery(hql, Payment.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }
}