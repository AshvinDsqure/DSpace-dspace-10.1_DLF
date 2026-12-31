/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.repository;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.WorkFlowProcessMasterRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.content.WorkFlowProcessMasterNameException;
import org.dspace.content.service.WorkFlowProcessMasterService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/**
 * REST repository for workflow process masters.
 *
 * @author ashvinmajethiya
 */
@Component(WorkFlowProcessMasterRest.CATEGORY + "." + WorkFlowProcessMasterRest.PLURAL_NAME)
public class WorkFlowProcessMasterRepository
    extends DSpaceObjectRestRepository<WorkFlowProcessMaster, WorkFlowProcessMasterRest> {

    /** Masters used internally by the workflow, which are not listed. */
    private static final List<String> HIDDEN_MASTERS =
        List.of("Workflow Status", "Workflow Type", "Action", "Workflow User Type", "Draft Type");

    @Autowired
    private WorkFlowProcessMasterService workFlowProcessMasterService;

    @Autowired
    private ObjectMapper mapper;

    public WorkFlowProcessMasterRepository(WorkFlowProcessMasterService dsoService) {
        super(dsoService);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public WorkFlowProcessMasterRest findOne(Context context, UUID uuid) {
        try {
            WorkFlowProcessMaster master = workFlowProcessMasterService.find(context, uuid);
            return master == null ? null : converter.toRest(master, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Page<WorkFlowProcessMasterRest> findAll(Context context, Pageable pageable) {
        try {
            int total = workFlowProcessMasterService.countRows(context);
            List<WorkFlowProcessMaster> masters = workFlowProcessMasterService.findAll(context).stream()
                .filter(master -> master.getMastername() == null
                    || !HIDDEN_MASTERS.contains(master.getMastername()))
                .toList();
            return converter.toRestPage(masters, pageable, total, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected WorkFlowProcessMasterRest createAndReturn(Context context) throws AuthorizeException, SQLException {
        WorkFlowProcessMasterRest rest;
        try {
            rest = mapper.readerFor(WorkFlowProcessMasterRest.class)
                         .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                         .readValue(getRequestService().getCurrentRequest().getHttpServletRequest().getInputStream());
        } catch (IOException e) {
            throw new UnprocessableEntityException("Error parsing request body.", e);
        }
        WorkFlowProcessMaster master = new WorkFlowProcessMaster();
        master.setMastername(rest.getMastername());
        try {
            master = workFlowProcessMasterService.create(context, master);
        } catch (WorkFlowProcessMasterNameException e) {
            throw new UnprocessableEntityException(e.getMessage(), e);
        }
        return converter.toRest(master, utils.obtainProjection());
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected WorkFlowProcessMasterRest put(Context context, HttpServletRequest request, String apiCategory,
                                            String model, UUID id, JsonNode jsonNode)
        throws SQLException, AuthorizeException {
        WorkFlowProcessMasterRest rest;
        try {
            rest = mapper.readerFor(WorkFlowProcessMasterRest.class)
                         .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                         .readValue(jsonNode);
        } catch (IOException e) {
            throw new UnprocessableEntityException("Error parsing request body.", e);
        }
        WorkFlowProcessMaster master = workFlowProcessMasterService.find(context, id);
        if (master == null) {
            throw new ResourceNotFoundException("Workflow process master with id: " + id + " not found");
        }
        try {
            workFlowProcessMasterService.rename(context, master, rest.getMastername());
        } catch (WorkFlowProcessMasterNameException e) {
            throw new UnprocessableEntityException(e.getMessage(), e);
        }
        return converter.toRest(master, utils.obtainProjection());
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected void delete(Context context, UUID id) throws AuthorizeException {
        try {
            WorkFlowProcessMaster master = workFlowProcessMasterService.find(context, id);
            if (master == null) {
                throw new ResourceNotFoundException("Workflow process master with id: " + id + " not found");
            }
            workFlowProcessMasterService.delete(context, master);
        } catch (SQLException | IOException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Class<WorkFlowProcessMasterRest> getDomainClass() {
        return WorkFlowProcessMasterRest.class;
    }
}
