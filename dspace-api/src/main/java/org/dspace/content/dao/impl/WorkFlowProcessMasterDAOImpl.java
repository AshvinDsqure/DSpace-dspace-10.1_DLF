/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao.impl;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.persistence.Query;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.content.WorkFlowProcessMaster_;
import org.dspace.content.dao.WorkFlowProcessMasterDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

/**
 * Hibernate implementation of {@link WorkFlowProcessMasterDAO}.
 */
public class WorkFlowProcessMasterDAOImpl extends AbstractHibernateDAO<WorkFlowProcessMaster>
    implements WorkFlowProcessMasterDAO {

    protected WorkFlowProcessMasterDAOImpl() {
        super();
    }

    @Override
    public WorkFlowProcessMaster findByLegacyId(Context context, int legacyId, Class<WorkFlowProcessMaster> clazz)
        throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return count(createQuery(context, "SELECT count(*) FROM WorkFlowProcessMaster"));
    }

    @Override
    public WorkFlowProcessMaster findByName(Context context, String name) throws SQLException {
        CriteriaBuilder criteriaBuilder = getCriteriaBuilder(context);
        CriteriaQuery<WorkFlowProcessMaster> criteriaQuery =
            getCriteriaQuery(criteriaBuilder, WorkFlowProcessMaster.class);
        Root<WorkFlowProcessMaster> root = criteriaQuery.from(WorkFlowProcessMaster.class);
        criteriaQuery.select(root)
                     .where(criteriaBuilder.equal(root.get(WorkFlowProcessMaster_.mastername), name));
        return singleResult(context, criteriaQuery);
    }

    @Override
    public WorkFlowProcessMaster findByNameIgnoreCase(Context context, String name) throws SQLException {
        Query query = createQuery(context,
            "SELECT m FROM WorkFlowProcessMaster m WHERE lower(trim(m.mastername)) = lower(:name)");
        query.setParameter("name", name.trim());
        List<WorkFlowProcessMaster> masters = findMany(context, query);
        return masters.isEmpty() ? null : masters.get(0);
    }

    @Override
    public boolean isNameTaken(Context context, String name, UUID excludeId) throws SQLException {
        String hql = "SELECT count(*) FROM WorkFlowProcessMaster m WHERE lower(trim(m.mastername)) = lower(:name)";
        if (excludeId != null) {
            hql += " AND m.id <> :excludeId";
        }
        Query query = createQuery(context, hql);
        query.setParameter("name", name.trim());
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        return count(query) > 0;
    }
}
