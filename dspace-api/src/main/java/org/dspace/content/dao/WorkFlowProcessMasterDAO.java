/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.dao;

import java.sql.SQLException;
import java.util.UUID;

import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.core.Context;

/**
 * Database access for {@link WorkFlowProcessMaster}.
 */
public interface WorkFlowProcessMasterDAO extends DSpaceObjectLegacySupportDAO<WorkFlowProcessMaster> {

    int countRows(Context context) throws SQLException;

    WorkFlowProcessMaster findByName(Context context, String name) throws SQLException;

    WorkFlowProcessMaster findByNameIgnoreCase(Context context, String name) throws SQLException;

    /**
     * Whether a master other than the excluded one has this name, ignoring case and surrounding spaces.
     *
     * @param context   DSpace context object
     * @param name      the name
     * @param excludeId id of the master to ignore, may be null
     * @return true if the name is used
     * @throws SQLException if database error
     */
    boolean isNameTaken(Context context, String name, UUID excludeId) throws SQLException;
}
