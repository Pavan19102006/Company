package com.company.procurepulse.dao;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.hibernate.Session;

public class DashboardDao {
	public BigDecimal totalSpendMTD(Session session, int year, int month) {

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
	
	public List<Object[]> spendByDepartment(Session session, int year) {

	    String hql = "select i.deptId, sum(i.amount) " +
	                 "from Invoice i " +
	                 "where year(i.invoiceDate)=:yy " +
	                 "and i.status in ('APPROVED','PARTIALLY_PAID','PAID') " +
	                 "group by i.deptId " +
	                 "order by sum(i.amount) desc";

	    return session.createQuery(hql, Object[].class)
	            .setParameter("yy", year)
	            .getResultList();
	}
	
	public List<Object[]> invoiceStatusDistribution(Session session) {

	    String hql = "select i.status, count(i) " +
	                 "from Invoice i group by i.status";

	    return session.createQuery(hql, Object[].class)
	            .getResultList();
	}
	
	public BigDecimal overdueAmount(Session session, LocalDate today) {

	    String hql = "select coalesce(sum(i.amount),0) " +
	                 "from Invoice i " +
	                 "where i.dueDate < :today " +
	                 "and i.status not in ('PAID','CANCELLED')";

	    return session.createQuery(hql, BigDecimal.class)
	            .setParameter("today", today)
	            .uniqueResult();
	}
	
	public List<Object[]> agingBuckets(
	        Session session,
	        LocalDate today,
	        LocalDate d7,
	        LocalDate d30) {

	    String hql =
	        "select " +
	        "case " +
	        " when i.dueDate >= :today then 'NOT_DUE' " +
	        " when i.dueDate >= :d7 then '1_7_DAYS' " +
	        " when i.dueDate >= :d30 then '8_30_DAYS' " +
	        " else '30_PLUS' end, " +
	        "count(i), sum(i.amount) " +
	        "from Invoice i " +
	        "where i.status not in ('PAID','CANCELLED') " +
	        "group by " +
	        "case " +
	        " when i.dueDate >= :today then 'NOT_DUE' " +
	        " when i.dueDate >= :d7 then '1_7_DAYS' " +
	        " when i.dueDate >= :d30 then '8_30_DAYS' " +
	        " else '30_PLUS' end";

	    return session.createQuery(hql, Object[].class)
	            .setParameter("today", today)
	            .setParameter("d7", d7)
	            .setParameter("d30", d30)
	            .getResultList();
	}
	
	public List<Object[]> paymentModeMix(Session session, int year, int month) {

	    String hql = "select p.mode, count(p), sum(p.paidAmount) " +
	                 "from Payment p " +
	                 "where year(p.paidOn)=:yy and month(p.paidOn)=:mm " +
	                 "group by p.mode " +
	                 "order by sum(p.paidAmount) desc";

	    return session.createQuery(hql, Object[].class)
	            .setParameter("yy", year)
	            .setParameter("mm", month)
	            .getResultList();
	}
}