/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.content.WorkFlowProcessMasterValue;
import org.dspace.core.Context;

/**
 * Database access for {@link WorkFlowProcessMasterValue}.
 */
public interface WorkFlowProcessMasterValueDAO extends DSpaceObjectLegacySupportDAO<WorkFlowProcessMasterValue> {

    int countRows(Context context) throws SQLException;

    List<WorkFlowProcessMasterValue> findByType(Context context, UUID masterId) throws SQLException;

    WorkFlowProcessMasterValue findByName(Context context, String name, WorkFlowProcessMaster workFlowProcessMaster)
        throws SQLException;

    /**
     * Whether a value, not deleted and other than the excluded one, of the master has this primary value,
     * ignoring case and surrounding spaces.
     *
     * @param context      DSpace context object
     * @param masterId     id of the master
     * @param primaryvalue the primary value
     * @param excludeId    id of the value to ignore, may be null
     * @return true if the primary value is used
     * @throws SQLException if database error
     */
    boolean isPrimaryvalueTaken(Context context, UUID masterId, String primaryvalue, UUID excludeId)
        throws SQLException;

    int countfindByType(Context context, String mastername) throws SQLException;

    List<WorkFlowProcessMasterValue> searchByDepartment(Context context, UUID masterId, String search)
        throws SQLException;
}
