package com.company.procurepulse.dao;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.Session;

import com.company.procurepulse.entity.AuditLog;

public class AuditLogDao {

    /* =========================
       CREATE
       ========================= */

    public void save(Session session, AuditLog log) {
        session.persist(log);
    }

    /* =========================
       READ
       ========================= */

    // Find audit logs in date range
    public List<AuditLog> findByDateRange(
            Session session,
            LocalDateTime from,
            LocalDateTime to) {

        String hql = "from AuditLog a " +
                     "where a.atTime between :from and :to " +
                     "order by a.atTime desc";

        return session.createQuery(hql, AuditLog.class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    /* =========================
       DASHBOARD HQL
       ========================= */

    // Count actions for dashboard (R20)
    public List<Object[]> countByAction(
            Session session,
            LocalDateTime from,
            LocalDateTime to) {

        String hql = "select a.action, count(a) " +
                     "from AuditLog a " +
                     "where a.atTime between :from and :to " +
                     "group by a.action " +
                     "order by count(a) desc";

        return session.createQuery(hql, Object[].class)
                .setParameter("from", from)
                .setParameter("to", to)
                .getResultList();
    }

    /* =========================
       CLEANUP / RETENTION
       ========================= */

    // Delete old audit logs (retention policy)
    public int deleteOlderThan(Session session, LocalDateTime cutoff) {

        String hql = "delete from AuditLog a where a.atTime < :cutoff";

        return session.createQuery(hql)
                .setParameter("cutoff", cutoff)
                .executeUpdate();
    }
}