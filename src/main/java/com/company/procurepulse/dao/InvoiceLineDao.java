package com.company.procurepulse.dao;

import org.hibernate.Session;

import com.company.procurepulse.entity.InvoiceLine;

public class InvoiceLineDao {

    public void save(Session session, InvoiceLine line) {
        session.persist(line);
    }

    public int deleteByInvoiceId(Session session, Long invoiceId) {
        String hql = "delete from InvoiceLine l where l.invoiceId = :invId";
        return session.createQuery(hql)
                .setParameter("invId", invoiceId)
                .executeUpdate();
    }
}