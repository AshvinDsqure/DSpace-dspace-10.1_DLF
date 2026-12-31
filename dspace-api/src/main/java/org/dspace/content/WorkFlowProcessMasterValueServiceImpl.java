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
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.dao.WorkFlowProcessMasterValueDAO;
import org.dspace.content.service.WorkFlowProcessMasterValueService;
import org.dspace.core.Constants;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Service implementation for {@link WorkFlowProcessMasterValue}.
 *
 * @author ashvinmajethiya
 */
public class WorkFlowProcessMasterValueServiceImpl extends DSpaceObjectServiceImpl<WorkFlowProcessMasterValue>
    implements WorkFlowProcessMasterValueService {

    private static final Logger log = LogManager.getLogger();

    @Autowired
    protected WorkFlowProcessMasterValueDAO workFlowProcessMasterValueDAO;

    protected WorkFlowProcessMasterValueServiceImpl() {
        super();
    }

    @Override
    public WorkFlowProcessMasterValue find(Context context, UUID uuid) throws SQLException {
        return workFlowProcessMasterValueDAO.findByID(context, WorkFlowProcessMasterValue.class, uuid);
    }

    @Override
    public WorkFlowProcessMasterValue findByIdOrLegacyId(Context context, String id) throws SQLException {
        return null;
    }

    @Override
    public WorkFlowProcessMasterValue findByLegacyId(Context context, int id) throws SQLException {
        return null;
    }

    @Override
    public List<WorkFlowProcessMasterValue> findAll(Context context) throws SQLException {
        return workFlowProcessMasterValueDAO.findAll(context, WorkFlowProcessMasterValue.class);
    }

    @Override
    public List<WorkFlowProcessMasterValue> findAll(Context context, Integer limit, Integer offset)
        throws SQLException {
        return workFlowProcessMasterValueDAO.findAll(context, WorkFlowProcessMasterValue.class, limit, offset);
    }

    @Override
    public int countRows(Context context) throws SQLException {
        return workFlowProcessMasterValueDAO.countRows(context);
    }

    @Override
    public List<WorkFlowProcessMasterValue> findByType(Context context, String masterId) throws SQLException {
        UUID uuid;
        try {
            uuid = UUID.fromString(masterId);
        } catch (IllegalArgumentException e) {
            log.warn("No workflow process master found for type '{}'", masterId);
            return new ArrayList<>();
        }
        return workFlowProcessMasterValueDAO.findByType(context, uuid);
    }

    @Override
    public WorkFlowProcessMasterValue findByName(Context context, String name,
                                                 WorkFlowProcessMaster workFlowProcessMaster) throws SQLException {
        return workFlowProcessMasterValueDAO.findByName(context, name, workFlowProcessMaster);
    }

    @Override
    public int countfindByType(Context context, String mastername) throws SQLException {
        return workFlowProcessMasterValueDAO.countfindByType(context, mastername);
    }

    @Override
    public List<WorkFlowProcessMasterValue> searchByDepartment(Context context, UUID masterId, String search)
        throws SQLException {
        return workFlowProcessMasterValueDAO.searchByDepartment(context, masterId, search);
    }

    @Override
    public WorkFlowProcessMasterValue create(Context context, WorkFlowProcessMasterValue workFlowProcessMasterValue)
        throws SQLException, AuthorizeException {
        WorkFlowProcessMaster master = workFlowProcessMasterValue.getWorkflowprocessmaster();
        if (master == null) {
            throw new WorkFlowProcessMasterValueException("Workflow process master is required");
        }
        String primaryvalue = requirePrimaryvalue(workFlowProcessMasterValue.getPrimaryvalue());
        checkNotTaken(context, master, primaryvalue, null);
        workFlowProcessMasterValue.setPrimaryvalue(primaryvalue);
        return workFlowProcessMasterValueDAO.create(context, workFlowProcessMasterValue);
    }

    @Override
    public void change(Context context, WorkFlowProcessMasterValue value, WorkFlowProcessMaster master,
                       String primaryvalue) throws SQLException, AuthorizeException {
        String trimmed = requirePrimaryvalue(primaryvalue);
        boolean changed = !Objects.equals(master, value.getWorkflowprocessmaster())
            || !trimmed.equalsIgnoreCase(StringUtils.trim(value.getPrimaryvalue()));
        if (changed && master != null) {
            checkNotTaken(context, master, trimmed, value.getID());
        }
        value.setWorkflowprocessmaster(master);
        value.setPrimaryvalue(trimmed);
        update(context, value);
    }

    private String requirePrimaryvalue(String primaryvalue) {
        String trimmed = StringUtils.trimToNull(primaryvalue);
        if (trimmed == null) {
            throw new WorkFlowProcessMasterValueException("Primary value is required and cannot be empty");
        }
        return trimmed;
    }

    private void checkNotTaken(Context context, WorkFlowProcessMaster master, String primaryvalue, UUID ownId)
        throws SQLException {
        if (workFlowProcessMasterValueDAO.isPrimaryvalueTaken(context, master.getID(), primaryvalue, ownId)) {
            throw new WorkFlowProcessMasterValueException("Primary value '" + primaryvalue
                + "' already exists in master '" + master.getMastername() + "'");
        }
    }

    @Override
    public void update(Context context, WorkFlowProcessMasterValue workFlowProcessMasterValue)
        throws SQLException, AuthorizeException {
        workFlowProcessMasterValueDAO.save(context, workFlowProcessMasterValue);
    }

    @Override
    public void updateLastModified(Context context, WorkFlowProcessMasterValue dso)
        throws SQLException, AuthorizeException {
        // no last modified date for this type
    }

    @Override
    public void delete(Context context, WorkFlowProcessMasterValue dso)
        throws SQLException, AuthorizeException, IOException {
        workFlowProcessMasterValueDAO.delete(context, dso);
    }

    @Override
    public int getSupportsTypeConstant() {
        return Constants.WORKFLOWPROCESSMASTERVALUE;
    }
}
