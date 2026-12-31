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
import org.dspace.content.WorkFlowProcessMasterValue;
import org.dspace.content.WorkFlowProcessMasterValue_;
import org.dspace.content.dao.WorkFlowProcessMasterValueDAO;
import org.dspace.core.AbstractHibernateDAO;
import org.dspace.core.Context;

/**
 * Hibernate implementation of {@link WorkFlowProcessMasterValueDAO}.
 */
public class WorkFlowProcessMasterValueDAOImpl extends AbstractHibernateDAO<WorkFlowProcessMasterValue>
    implements WorkFlowProcessMasterValueDAO {

    protected WorkFlowProcessMasterValueDAOImpl() {
        super();
    }

    @Override
    public WorkFlowProcessMasterValue findByLegacyId(Context context, int legacyId,
                                                     Class<WorkFlowProcessMasterValue> clazz) throws SQLException {
        return null;
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return count(createQuery(context, "SELECT count(*) FROM WorkFlowProcessMasterValue"));
    }

    @Override
    public List<WorkFlowProcessMasterValue> findByType(Context context, UUID masterId) throws SQLException {
        Query query = createQuery(context, "SELECT mv FROM WorkFlowProcessMasterValue mv "
            + "JOIN mv.workflowprocessmaster m WHERE m.id = :master AND mv.isdelete = :isdelete "
            + "ORDER BY mv.primaryvalue ASC");
        query.setParameter("master", masterId);
        query.setParameter("isdelete", false);
        return findMany(context, query);
    }

    @Override
    public WorkFlowProcessMasterValue findByName(Context context, String name,
                                                 WorkFlowProcessMaster workFlowProcessMaster) throws SQLException {
        CriteriaBuilder criteriaBuilder = getCriteriaBuilder(context);
        CriteriaQuery<WorkFlowProcessMasterValue> criteriaQuery =
            getCriteriaQuery(criteriaBuilder, WorkFlowProcessMasterValue.class);
        Root<WorkFlowProcessMasterValue> root = criteriaQuery.from(WorkFlowProcessMasterValue.class);
        criteriaQuery.select(root).where(criteriaBuilder.and(
            criteriaBuilder.equal(root.get(WorkFlowProcessMasterValue_.primaryvalue), name),
            criteriaBuilder.equal(root.get(WorkFlowProcessMasterValue_.workflowprocessmaster),
                                  workFlowProcessMaster)));
        return singleResult(context, criteriaQuery);
    }

    @Override
    public boolean isPrimaryvalueTaken(Context context, UUID masterId, String primaryvalue, UUID excludeId)
        throws SQLException {
        String hql = "SELECT count(*) FROM WorkFlowProcessMasterValue mv "
            + "WHERE mv.workflowprocessmaster.id = :master AND (mv.isdelete IS NULL OR mv.isdelete = false) "
            + "AND lower(trim(mv.primaryvalue)) = lower(:primaryvalue)";
        if (excludeId != null) {
            hql += " AND mv.id <> :excludeId";
        }
        Query query = createQuery(context, hql);
        query.setParameter("master", masterId);
        query.setParameter("primaryvalue", primaryvalue.trim());
        if (excludeId != null) {
            query.setParameter("excludeId", excludeId);
        }
        return count(query) > 0;
    }

    @Override
    public int countfindByType(Context context, String mastername) throws SQLException {
        Query query = createQuery(context, "SELECT count(mv) FROM WorkFlowProcessMasterValue mv "
            + "JOIN mv.workflowprocessmaster m WHERE m.mastername = :mastername");
        query.setParameter("mastername", mastername);
        return count(query);
    }

    @Override
    public List<WorkFlowProcessMasterValue> searchByDepartment(Context context, UUID masterId, String search)
        throws SQLException {
        Query query = createQuery(context, "SELECT mv FROM WorkFlowProcessMasterValue mv "
            + "JOIN mv.workflowprocessmaster m WHERE m.id = :master AND lower(mv.primaryvalue) LIKE :search");
        query.setParameter("master", masterId);
        query.setParameter("search", "%" + search.toLowerCase() + "%");
        return findMany(context, query);
    }
}
