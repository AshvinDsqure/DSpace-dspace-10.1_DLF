/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content.service;

import java.sql.SQLException;
import java.util.List;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.core.Context;

/**
 * Business logic for {@link WorkFlowProcessMaster}.
 *
 * @author ashvinmajethiya
 */
public interface WorkFlowProcessMasterService
    extends DSpaceObjectService<WorkFlowProcessMaster>, DSpaceObjectLegacySupportService<WorkFlowProcessMaster> {

    List<WorkFlowProcessMaster> findAll(Context context) throws SQLException;

    /**
     * Get a page of masters.
     *
     * @param context DSpace context object
     * @param limit   limit
     * @param offset  offset
     * @return the masters
     * @throws SQLException if database error
     */
    List<WorkFlowProcessMaster> findAll(Context context, Integer limit, Integer offset) throws SQLException;

    /**
     * Store a new master. Its name is trimmed, and must not be empty or used by another master
     * (ignoring case).
     *
     * @param context               DSpace context object
     * @param workFlowProcessMaster the new master
     * @return the stored master
     * @throws SQLException       if database error
     * @throws AuthorizeException if not authorized
     * @throws org.dspace.content.WorkFlowProcessMasterNameException if the name is empty or already used
     */
    WorkFlowProcessMaster create(Context context, WorkFlowProcessMaster workFlowProcessMaster)
        throws SQLException, AuthorizeException;

    /**
     * Change the name of an existing master, with the same rules for the name as on create.
     *
     * @param context DSpace context object
     * @param master  the master to rename
     * @param name    the new name
     * @throws SQLException       if database error
     * @throws AuthorizeException if not authorized
     * @throws org.dspace.content.WorkFlowProcessMasterNameException if the name is empty or already used
     */
    void rename(Context context, WorkFlowProcessMaster master, String name) throws SQLException, AuthorizeException;

    int countRows(Context context) throws SQLException;

    WorkFlowProcessMaster findByName(Context context, String name) throws SQLException;

    /**
     * Find a master by name, ignoring case and surrounding spaces.
     *
     * @param context DSpace context object
     * @param name    the name
     * @return the master, or null
     * @throws SQLException if database error
     */
    WorkFlowProcessMaster findByNameIgnoreCase(Context context, String name) throws SQLException;
}
