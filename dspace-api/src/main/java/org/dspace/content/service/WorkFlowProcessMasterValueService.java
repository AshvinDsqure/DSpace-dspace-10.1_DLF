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
import java.util.UUID;

import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.content.WorkFlowProcessMasterValue;
import org.dspace.core.Context;

/**
 * Business logic for {@link WorkFlowProcessMasterValue}.
 *
 * @author ashvinmajethiya
 */
public interface WorkFlowProcessMasterValueService
    extends DSpaceObjectService<WorkFlowProcessMasterValue>,
    DSpaceObjectLegacySupportService<WorkFlowProcessMasterValue> {

    List<WorkFlowProcessMasterValue> findAll(Context context) throws SQLException;

    /**
     * Get a page of master values.
     *
     * @param context DSpace context object
     * @param limit   limit
     * @param offset  offset
     * @return the values
     * @throws SQLException if database error
     */
    List<WorkFlowProcessMasterValue> findAll(Context context, Integer limit, Integer offset) throws SQLException;

    /**
     * Store a new value. Its primary value is trimmed, must not be empty, and must not be used by another
     * value, not deleted, of the same master (ignoring case).
     *
     * @param context                    DSpace context object
     * @param workFlowProcessMasterValue the new value, with its master set
     * @return the stored value
     * @throws SQLException       if database error
     * @throws AuthorizeException if not authorized
     * @throws org.dspace.content.WorkFlowProcessMasterValueException if the rules above are not met
     */
    WorkFlowProcessMasterValue create(Context context, WorkFlowProcessMasterValue workFlowProcessMasterValue)
        throws SQLException, AuthorizeException;

    /**
     * Set the master and primary value of an existing value and store it, with the same rules as on create.
     * The duplicate check is only made if the master or the primary value changes.
     *
     * @param context      DSpace context object
     * @param value        the value to change, still holding its old master and primary value
     * @param master       the new master
     * @param primaryvalue the new primary value
     * @throws SQLException       if database error
     * @throws AuthorizeException if not authorized
     * @throws org.dspace.content.WorkFlowProcessMasterValueException if the rules are not met
     */
    void change(Context context, WorkFlowProcessMasterValue value, WorkFlowProcessMaster master,
                String primaryvalue) throws SQLException, AuthorizeException;

    int countRows(Context context) throws SQLException;

    /**
     * Get all values, not deleted, of the master with the given UUID, ordered by primary value.
     *
     * @param context  DSpace context object
     * @param masterId UUID of the master
     * @return the values, empty if masterId is not a UUID
     * @throws SQLException if database error
     */
    List<WorkFlowProcessMasterValue> findByType(Context context, String masterId) throws SQLException;

    WorkFlowProcessMasterValue findByName(Context context, String name, WorkFlowProcessMaster workFlowProcessMaster)
        throws SQLException;

    int countfindByType(Context context, String mastername) throws SQLException;

    List<WorkFlowProcessMasterValue> searchByDepartment(Context context, UUID masterId, String search)
        throws SQLException;
}
