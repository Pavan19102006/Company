package com.company.procurepulse.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.Session;

import com.company.procurepulse.entity.Invoice;

public class InvoiceDao {

    /* =========================
       CREATE
       ========================= */

    public void save(Session session, Invoice invoice) {
        session.persist(invoice);
    }

    /* =========================
       READ
       ========================= */

    // Find by invoice number
    public Invoice findByInvoiceNo(Session session, String invoiceNo) {
        String hql = "from Invoice i where i.invoiceNo = :invNo";
        return session.createQuery(hql, Invoice.class)
                .setParameter("invNo", invoiceNo)
                .uniqueResult();
    }

    // Find by ID
    public Invoice findById(Session session, Long id) {
        return session.get(Invoice.class, id);
    }

    // Department invoices in date range (pagination ready)
    public List<Invoice> findByDepartmentAndDateRange(
            Session session,
            Long deptId,
            LocalDate from,
            LocalDate to,
            int page,
            int size) {

        String hql = "from Invoice i " +
                     "where i.deptId = :deptId " +
                     "and i.invoiceDate between :from and :to " +
                     "order by i.invoiceDate desc";

        return session.createQuery(hql, Invoice.class)
                .setParameter("deptId", deptId)
                .setParameter("from", from)
                .setParameter("to", to)
                .setFirstResult(page * size)
                .setMaxResults(size)
                .getResultList();
    }

    // Overdue invoices
    public List<Invoice> findOverdue(Session session, LocalDate today) {
        String hql = "from Invoice i " +
                     "where i.dueDate < :today " +
                     "and i.status not in ('PAID','CANCELLED') " +
                     "order by i.dueDate asc";

        return session.createQuery(hql, Invoice.class)
                .setParameter("today", today)
                .getResultList();
    }

    /* =========================
       DASHBOARD HQL
       ========================= */

    // Total spend for statuses
    public BigDecimal totalSpend(Session session, int year, int month) {
        String hql = "select coalesce(sum(i.amount),0) " +
                     "from Invoice i " +
                     "where year(i.invoiceDate)=:yy " +
                     "and month(i.invoiceDate)=:mm " +
                     "and i.status in ('APPROVED','PARTIALLY_PAID','PAID')";

        return session.createQuery(hql, BigDecimal.class)
                .setParameter("yy", year)
                .setParameter("mm", month)
                .uniqueResult();
    }

    // Count by status
    public List<Object[]> countByStatus(Session session) {
        String hql = "select i.status, count(i) " +
                     "from Invoice i group by i.status";

        return session.createQuery(hql, Object[].class)
                .getResultList();
    }

    /* =========================
       UPDATE
       ========================= */

    public void update(Session session, Invoice invoice) {
        session.merge(invoice);
    }

    /* =========================
       BULK HQL
       ========================= */

    // Bulk mark overdue
    public int markOverdue(Session session, LocalDate today) {
        String hql = "update Invoice i set i.status = 'OVERDUE' " +
                     "where i.dueDate < :today " +
                     "and i.status not in ('PAID','CANCELLED')";

        return session.createQuery(hql)
                .setParameter("today", today)
                .executeUpdate();
    }
}