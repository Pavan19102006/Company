package com.company.procurepulse.service;

import org.hibernate.Session;
import org.hibernate.Transaction;

import com.company.procurepulse.config.HibernateUtil;
import com.company.procurepulse.dao.AuditLogDao;
import com.company.procurepulse.dao.VendorDao;
import com.company.procurepulse.entity.AuditLog;
import com.company.procurepulse.entity.Vendor;

public class VendorService {

    private final VendorDao vendorDao = new VendorDao();
    private final AuditLogDao auditLogDao = new AuditLogDao();

    /* =====================================================
       UC1 – Vendor Onboarding (Create)
       ===================================================== */

    public Long createVendor(Vendor vendor, String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            // Validation: unique vendorCode
            if (vendorDao.existsByVendorCode(session, vendor.getVendorCode())) {
                throw new RuntimeException("Vendor code already exists");
            }

            // Default status
            if (vendor.getStatus() == null) {
                vendor.setStatus("ACTIVE");
            }

            // Persist vendor
            vendorDao.save(session, vendor);

            // Audit log
            AuditLog log = new AuditLog(
                    "Vendor",
                    vendor.getId(),
                    "VENDOR_CREATED",
                    actor,
                    "Vendor onboarded"
            );
            auditLogDao.save(session, log);

            tx.commit();
            return vendor.getId();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC2 – Vendor Update (Update)
       ===================================================== */

    public void updateVendor(
            String vendorCode,
            String email,
            String phone,
            String gstin,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Vendor vendor = vendorDao.findByVendorCode(session, vendorCode);
            if (vendor == null) {
                throw new RuntimeException("Vendor not found");
            }

            // Allowed updates
            vendor.setEmail(email);
            vendor.setPhone(phone);
            vendor.setGstin(gstin);

            vendorDao.update(session, vendor);

            AuditLog log = new AuditLog(
                    "Vendor",
                    vendor.getId(),
                    "VENDOR_UPDATED",
                    actor,
                    "Contact/GST updated"
            );
            auditLogDao.save(session, log);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }

    /* =====================================================
       UC3 – Vendor Freeze / Blacklist (Update)
       ===================================================== */

    public void changeVendorStatus(
            String vendorCode,
            String newStatus,
            String reason,
            String actor) {

        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Vendor vendor = vendorDao.findByVendorCode(session, vendorCode);
            if (vendor == null) {
                throw new RuntimeException("Vendor not found");
            }

            if (!newStatus.equals("ACTIVE")
                    && !newStatus.equals("ON_HOLD")
                    && !newStatus.equals("BLACKLISTED")) {
                throw new RuntimeException("Invalid vendor status");
            }

            vendor.setStatus(newStatus);
            vendorDao.update(session, vendor);

            AuditLog log = new AuditLog(
                    "Vendor",
                    vendor.getId(),
                    "VENDOR_STATUS_CHANGED",
                    actor,
                    reason
            );
            auditLogDao.save(session, log);

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            throw e;
        }
    }
}