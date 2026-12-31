/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.converter;

import java.sql.SQLException;
import java.util.UUID;

import org.apache.commons.lang3.StringUtils;
import org.dspace.app.rest.model.WorkFlowProcessMasterValueRest;
import org.dspace.app.rest.projection.Projection;
import org.dspace.content.WorkFlowProcessMasterValue;
import org.dspace.content.service.WorkFlowProcessMasterValueService;
import org.dspace.core.Context;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Converter between {@link WorkFlowProcessMasterValue} and {@link WorkFlowProcessMasterValueRest}.
 */
@Component
public class WorkFlowProcessMasterValueConverter
    extends DSpaceObjectConverter<WorkFlowProcessMasterValue, WorkFlowProcessMasterValueRest> {

    @Autowired
    private WorkFlowProcessMasterValueService masterValueService;

    @Override
    public Class<WorkFlowProcessMasterValue> getModelClass() {
        return WorkFlowProcessMasterValue.class;
    }

    @Override
    protected WorkFlowProcessMasterValueRest newInstance() {
        return new WorkFlowProcessMasterValueRest();
    }

    @Override
    public WorkFlowProcessMasterValueRest convert(WorkFlowProcessMasterValue obj, Projection projection) {
        WorkFlowProcessMasterValueRest rest = newInstance();
        rest.setProjection(projection);
        if (StringUtils.isNotBlank(obj.getPrimaryvalue())) {
            rest.setPrimaryvalue(obj.getPrimaryvalue());
        }
        if (StringUtils.isNotBlank(obj.getSecondaryvalue())) {
            rest.setSecondaryvalue(obj.getSecondaryvalue());
        }
        if (obj.getLegacyId() != null) {
            rest.setLegacyId(obj.getLegacyId());
        }
        rest.setUuid(obj.getID().toString());
        return rest;
    }

    /**
     * Copy the plain values of the request onto the entity. The owning master is resolved by the repository.
     *
     * @param obj  the entity to update
     * @param rest the request data
     * @return the updated entity
     */
    public WorkFlowProcessMasterValue convert(WorkFlowProcessMasterValue obj, WorkFlowProcessMasterValueRest rest) {
        if (StringUtils.isNotBlank(rest.getPrimaryvalue())) {
            obj.setPrimaryvalue(rest.getPrimaryvalue());
        }
        if (StringUtils.isNotBlank(rest.getSecondaryvalue())) {
            obj.setSecondaryvalue(rest.getSecondaryvalue());
        }
        return obj;
    }

    public WorkFlowProcessMasterValue convert(Context context, WorkFlowProcessMasterValueRest rest)
        throws SQLException {
        if (rest != null && StringUtils.isNotBlank(rest.getUuid())) {
            return masterValueService.find(context, UUID.fromString(rest.getUuid()));
        }
        return null;
    }
}
