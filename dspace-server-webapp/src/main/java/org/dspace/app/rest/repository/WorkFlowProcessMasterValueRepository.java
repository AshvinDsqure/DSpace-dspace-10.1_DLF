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
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.dspace.app.rest.Parameter;
import org.dspace.app.rest.SearchRestMethod;
import org.dspace.app.rest.converter.WorkFlowProcessMasterValueConverter;
import org.dspace.app.rest.exception.UnprocessableEntityException;
import org.dspace.app.rest.model.WorkFlowProcessMasterRest;
import org.dspace.app.rest.model.WorkFlowProcessMasterValueRest;
import org.dspace.authorize.AuthorizeException;
import org.dspace.content.WorkFlowProcessMaster;
import org.dspace.content.WorkFlowProcessMasterValue;
import org.dspace.content.WorkFlowProcessMasterValueException;
import org.dspace.content.service.WorkFlowProcessMasterService;
import org.dspace.content.service.WorkFlowProcessMasterValueService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.rest.webmvc.ResourceNotFoundException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;

/**
 * REST repository for workflow process master values.
 *
 * @author ashvinmajethiya
 */
@Component(WorkFlowProcessMasterValueRest.CATEGORY + "." + WorkFlowProcessMasterValueRest.PLURAL_NAME)
public class WorkFlowProcessMasterValueRepository
    extends DSpaceObjectRestRepository<WorkFlowProcessMasterValue, WorkFlowProcessMasterValueRest> {

    private static final String STATUS_MASTER = "Workflow Status";

    private static final String REFER_STATUS = "Refer";

    private static final List<String> PRIORITY_ORDER = List.of("Most Immediate", "High", "Medium", "Low");

    private static final String SEARCH_PERMISSION = "hasPermission(#uuid, 'NOTE', 'READ') "
        + "|| hasPermission(#uuid, 'ITEAM', 'WRITE') || hasPermission(#uuid, 'BITSTREAM','WRITE') "
        + "|| hasPermission(#uuid, 'COLLECTION', 'READ')";

    @Autowired
    private WorkFlowProcessMasterValueService workFlowProcessMasterValueService;

    @Autowired
    private WorkFlowProcessMasterService masterService;

    @Autowired
    private WorkFlowProcessMasterValueConverter workFlowProcessMasterValueConverter;

    @Autowired
    private ObjectMapper mapper;

    public WorkFlowProcessMasterValueRepository(WorkFlowProcessMasterValueService dsoService) {
        super(dsoService);
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public WorkFlowProcessMasterValueRest findOne(Context context, UUID uuid) {
        try {
            WorkFlowProcessMasterValue value = workFlowProcessMasterValueService.find(context, uuid);
            return value == null ? null : converter.toRest(value, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Page<WorkFlowProcessMasterValueRest> findAll(Context context, Pageable pageable) {
        try {
            int total = workFlowProcessMasterValueService.countRows(context);
            List<WorkFlowProcessMasterValue> values = workFlowProcessMasterValueService.findAll(context,
                pageable.getPageSize(), Math.toIntExact(pageable.getOffset()));
            return converter.toRestPage(values, pageable, total, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected WorkFlowProcessMasterValueRest createAndReturn(Context context)
        throws AuthorizeException, SQLException {
        WorkFlowProcessMasterValueRest rest;
        try {
            rest = mapper.readerFor(WorkFlowProcessMasterValueRest.class)
                         .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                         .readValue(getRequestService().getCurrentRequest().getHttpServletRequest().getInputStream());
        } catch (IOException e) {
            throw new UnprocessableEntityException("Error parsing request body.", e);
        }
        WorkFlowProcessMasterRest masterRest = rest.getWorkFlowProcessMaster();
        if (masterRest == null) {
            throw new UnprocessableEntityException("workFlowProcessMaster is required");
        }

        WorkFlowProcessMaster master;
        if (StringUtils.isNotBlank(masterRest.getUuid())) {
            master = findMaster(context, masterRest.getUuid());
            if (master == null) {
                throw new UnprocessableEntityException("Unknown workflow process master: " + masterRest.getUuid());
            }
        } else if (StringUtils.isNotBlank(masterRest.getMastername())) {
            master = masterService.findByNameIgnoreCase(context, masterRest.getMastername());
            if (master == null) {
                master = new WorkFlowProcessMaster();
                master.setMastername(masterRest.getMastername());
                master = masterService.create(context, master);
            }
        } else {
            throw new UnprocessableEntityException("MasterName can't be blank.");
        }

        WorkFlowProcessMasterValue value =
            workFlowProcessMasterValueConverter.convert(new WorkFlowProcessMasterValue(), rest);
        value.setWorkflowprocessmaster(master);
        value.setIsdelete(false);
        try {
            value = workFlowProcessMasterValueService.create(context, value);
        } catch (WorkFlowProcessMasterValueException e) {
            throw new UnprocessableEntityException(e.getMessage(), e);
        }
        return converter.toRest(value, utils.obtainProjection());
    }

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected WorkFlowProcessMasterValueRest put(Context context, HttpServletRequest request, String apiCategory,
                                                 String model, UUID id, JsonNode jsonNode)
        throws SQLException, AuthorizeException {
        WorkFlowProcessMasterValueRest rest;
        try {
            rest = mapper.readerFor(WorkFlowProcessMasterValueRest.class)
                         .without(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                         .readValue(jsonNode);
        } catch (IOException e) {
            throw new UnprocessableEntityException("Error parsing request body.", e);
        }
        WorkFlowProcessMasterValue value = workFlowProcessMasterValueService.find(context, id);
        if (value == null) {
            throw new ResourceNotFoundException("Workflow process master value with id: " + id + " not found");
        }
        WorkFlowProcessMaster master = value.getWorkflowprocessmaster();
        WorkFlowProcessMasterRest masterRest = rest.getWorkFlowProcessMaster();
        if (masterRest != null && StringUtils.isNotBlank(masterRest.getUuid())) {
            WorkFlowProcessMaster requested = findMaster(context, masterRest.getUuid());
            if (requested != null) {
                master = requested;
            }
        }
        if (StringUtils.isNotBlank(rest.getSecondaryvalue())) {
            value.setSecondaryvalue(rest.getSecondaryvalue());
        }
        String primaryvalue = StringUtils.isNotBlank(rest.getPrimaryvalue())
            ? rest.getPrimaryvalue() : value.getPrimaryvalue();
        try {
            workFlowProcessMasterValueService.change(context, value, master, primaryvalue);
        } catch (WorkFlowProcessMasterValueException e) {
            throw new UnprocessableEntityException(e.getMessage(), e);
        }
        return converter.toRest(value, utils.obtainProjection());
    }

    /**
     * Soft delete: the value is only flagged, as other records may still refer to it.
     */
    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    protected void delete(Context context, UUID id) throws AuthorizeException {
        try {
            WorkFlowProcessMasterValue value = workFlowProcessMasterValueService.find(context, id);
            if (value == null) {
                throw new ResourceNotFoundException("Workflow process master value with id: " + id + " not found");
            }
            value.setIsdelete(true);
            workFlowProcessMasterValueService.update(context, value);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    /**
     * All values, not deleted, of the master with the given name.
     *
     * @param type     master name or master UUID
     * @param pageable paging information
     * @return the values
     */
    @PreAuthorize(SEARCH_PERMISSION)
    @SearchRestMethod(name = "findByType")
    public Page<WorkFlowProcessMasterValueRest> findByType(@Parameter(value = "type", required = true) String type,
                                                           Pageable pageable) {
        try {
            Context context = obtainContext();
            int total = workFlowProcessMasterValueService.countfindByType(context, type);
            WorkFlowProcessMaster master = masterService.findByName(context, type);
            String masterId = master != null ? master.getID().toString() : type;
            Stream<WorkFlowProcessMasterValue> values =
                workFlowProcessMasterValueService.findByType(context, masterId).stream();

            if (STATUS_MASTER.equalsIgnoreCase(type)) {
                values = values.filter(v -> !REFER_STATUS.equals(v.getPrimaryvalue()));
            } else if ("Priority".equalsIgnoreCase(type)) {
                values = values.sorted(Comparator.comparingInt(v -> PRIORITY_ORDER.indexOf(v.getPrimaryvalue())));
            }
            List<WorkFlowProcessMasterValueRest> content = values
                .map(v -> workFlowProcessMasterValueConverter.convert(v, utils.obtainProjection()))
                .toList();
            return new PageImpl<>(content, pageable, total);
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @PreAuthorize(SEARCH_PERMISSION)
    @SearchRestMethod(name = "searchByDepartment")
    public Page<WorkFlowProcessMasterValueRest> searchByDepartment(
        @Parameter(value = "mastername", required = true) String mastername,
        @Parameter(value = "search", required = true) String search,
        Pageable pageable) {
        try {
            Context context = obtainContext();
            WorkFlowProcessMaster master = masterService.findByName(context, mastername);
            UUID masterId = master != null ? master.getID() : null;
            List<WorkFlowProcessMasterValue> values =
                workFlowProcessMasterValueService.searchByDepartment(context, masterId, search);
            return converter.toRestPage(values, pageable, 1000, utils.obtainProjection());
        } catch (SQLException e) {
            throw new RuntimeException(e.getMessage(), e);
        }
    }

    @Override
    public Class<WorkFlowProcessMasterValueRest> getDomainClass() {
        return WorkFlowProcessMasterValueRest.class;
    }

    private WorkFlowProcessMaster findMaster(Context context, String uuid) throws SQLException {
        try {
            return masterService.find(context, UUID.fromString(uuid));
        } catch (IllegalArgumentException e) {
            throw new UnprocessableEntityException("Invalid workflow process master id: " + uuid, e);
        }
    }
}
