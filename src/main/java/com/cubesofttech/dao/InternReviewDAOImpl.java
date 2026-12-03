package com.cubesofttech.dao;

import java.util.List;
import java.util.Map;

import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.transform.AliasToEntityMapResultTransformer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class InternReviewDAOImpl implements InternReviewDAO {

	@Autowired
	private SessionFactory sessionFactory;

	@SuppressWarnings("unchecked")
	@Override
	public List<Map<String, Object>> findPublished() throws Exception {
		Session session = this.sessionFactory.getCurrentSession();
		String sql = "SELECT ir.intern_review_id, ir.display_name, ir.review, "
				+ "ir.university, p.name AS position_name, f.path "
				+ "FROM intern_review ir "
				+ "LEFT JOIN position p ON p.position_id = ir.position_id "
				+ "LEFT JOIN file f ON f.file_id = ir.file_id "
				+ "WHERE ir.active = '1' "
				+ "AND (ir.public_date IS NULL OR ir.public_date <= CURDATE()) "
				+ "AND ir.review IS NOT NULL AND TRIM(ir.review) <> '' "
				+ "ORDER BY ir.public_date DESC, ir.intern_review_id DESC";
		SQLQuery query = session.createSQLQuery(sql);
		query.setResultTransformer(AliasToEntityMapResultTransformer.INSTANCE);
		return query.list();
	}
}
