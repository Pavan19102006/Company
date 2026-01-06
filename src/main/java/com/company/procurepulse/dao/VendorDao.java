package com.company.procurepulse.dao;

import java.util.List;

import org.hibernate.Session;

import com.company.procurepulse.entity.Vendor;

public class VendorDao {

    /* =========================
       CREATE
       ========================= */

    public void save(Session session, Vendor vendor) {
        session.persist(vendor);
    }

    /* =========================
       READ
       ========================= */

    // Find vendor by vendorCode
    public Vendor findByVendorCode(Session session, String vendorCode) {
        String hql = "from Vendor v where v.vendorCode = :code";
        return session.createQuery(hql, Vendor.class)
                .setParameter("code", vendorCode)
                .uniqueResult();
    }

    // Find vendor by ID
    public Vendor findById(Session session, Long id) {
        return session.get(Vendor.class, id);
    }

    // List all active vendors
    public List<Vendor> findActiveVendors(Session session) {
        String hql = "from Vendor v where v.status = :st order by v.name";
        return session.createQuery(hql, Vendor.class)
                .setParameter("st", "ACTIVE")
                .getResultList();
    }

    // Search vendor by keyword (name or code)
 // Search vendor by keyword (name or code)
    public List<Vendor> search(Session session, String keyword) {

        String hql = "from Vendor v " +
                     "where lower(v.name) like :kw " +
                     "or lower(v.vendorCode) like :kw " +
                     "order by v.name";

        return session.createQuery(hql, Vendor.class)
                .setParameter("kw", "%" + keyword.toLowerCase() + "%")
                .getResultList();
    }
    /* =========================
       VALIDATION
       ========================= */

    // Check if vendorCode exists
    public boolean existsByVendorCode(Session session, String vendorCode) {
        String hql = "select count(v) from Vendor v where v.vendorCode = :code";
        Long count = session.createQuery(hql, Long.class)
                .setParameter("code", vendorCode)
                .uniqueResult();
        return count != null && count > 0;
    }

    /* =========================
       UPDATE
       ========================= */

    public void update(Session session, Vendor vendor) {
        session.merge(vendor);
    }

    /* =========================
       DELETE (NOT USED)
       ========================= */
    // Vendors are never hard-deleted (status based)
}