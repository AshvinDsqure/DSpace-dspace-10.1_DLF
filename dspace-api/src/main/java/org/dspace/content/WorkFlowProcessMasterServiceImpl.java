/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.dao.WorkFlowProcessMasterDAO;
import org.dspace.content.service.WorkFlowProcessMasterService;
import org.dspace.core.Constants;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Service implementation for {@link WorkFlowProcessMaster}.
 *
 * @author ashvinmajethiya
 */
public class WorkFlowProcessMasterServiceImpl extends DSpaceObjectServiceImpl<WorkFlowProcessMaster>
    implements WorkFlowProcessMasterService {

    @Autowired
    protected WorkFlowProcessMasterDAO workFlowProcessMasterDAO;

    protected WorkFlowProcessMasterServiceImpl() {
        super();
    }

    @Override
    public WorkFlowProcessMaster find(Context context, UUID uuid) throws SQLException {
        return workFlowProcessMasterDAO.findByID(context, WorkFlowProcessMaster.class, uuid);
    }

    @Override
    public WorkFlowProcessMaster findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }

    @Override
    public WorkFlowProcessMaster findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }

    @Override
    public WorkFlowProcessMaster findByName(Context context, String name) throws SQLException {
        return workFlowProcessMasterDAO.findByName(context, name);
    }

    @Override
    public WorkFlowProcessMaster findByNameIgnoreCase(Context context, String name) throws SQLException {
        return workFlowProcessMasterDAO.findByNameIgnoreCase(context, name);
    }

    @Override
    public List<WorkFlowProcessMaster> findAll(Context context) throws SQLException {
        return workFlowProcessMasterDAO.findAll(context, WorkFlowProcessMaster.class);
    }

    @Override
    public List<WorkFlowProcessMaster> findAll(Context context, Integer limit, Integer offset) throws SQLException {
        return workFlowProcessMasterDAO.findAll(context, WorkFlowProcessMaster.class, limit, offset);
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return workFlowProcessMasterDAO.countRows(context);
    }

    @Override
    public WorkFlowProcessMaster create(Context context, WorkFlowProcessMaster workFlowProcessMaster)
        throws SQLException, AuthorizeException {
        workFlowProcessMaster.setMastername(
            validateName(context, workFlowProcessMaster.getMastername(), null));
        return workFlowProcessMasterDAO.create(context, workFlowProcessMaster);
    }

    @Override
    public void rename(Context context, WorkFlowProcessMaster master, String name)
        throws SQLException, AuthorizeException {
        // validate before changing the entity, otherwise the query would flush the new name first
        master.setMastername(validateName(context, name, master.getID()));
        update(context, master);
    }

    /**
     * Check that a name can be given to a master.
     *
     * @param context DSpace context object
     * @param name    the requested name
     * @param ownId   id of the master being renamed, or null for a new master
     * @return the trimmed name
     * @throws SQLException if database error
     */
    private String validateName(Context context, String name, UUID ownId) throws SQLException {
        String trimmed = StringUtils.trimToNull(name);
        if (trimmed == null) {
            throw new WorkFlowProcessMasterNameException("Master name is required and cannot be empty");
        }
        if (workFlowProcessMasterDAO.isNameTaken(context, trimmed, ownId)) {
            throw new WorkFlowProcessMasterNameException("Master name '" + trimmed + "' already exists");
        }
        return trimmed;
    }

    @Override
    public void update(Context context, WorkFlowProcessMaster workFlowProcessMaster)
        throws SQLException, AuthorizeException {
        workFlowProcessMasterDAO.save(context, workFlowProcessMaster);
    }

    @Override
    public void updateLastModified(Context context, WorkFlowProcessMaster dso)
        throws SQLException, AuthorizeException {
        // no last modified date and no event consumer for this type
        update(context, dso);
    }

    @Override
    public void delete(Context context, WorkFlowProcessMaster dso)
        throws SQLException, AuthorizeException, IOException {
        workFlowProcessMasterDAO.delete(context, dso);
    }

    @Override
    public int getSupportsTypeConstant() {
        return Constants.WORKFLOWPROCESSMASTER;
    }
}
