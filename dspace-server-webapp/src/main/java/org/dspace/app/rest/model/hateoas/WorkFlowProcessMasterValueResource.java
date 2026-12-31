/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.app.rest.model.hateoas;

import org.dspace.app.rest.model.WorkFlowProcessMasterRest;
import org.dspace.app.rest.model.WorkFlowProcessMasterValueRest;
import org.dspace.app.rest.model.hateoas.annotations.RelNameDSpaceResource;
import org.dspace.app.rest.utils.Utils;

/**
 * HAL resource for {@link WorkFlowProcessMasterValueRest}.
 *
 * The relation name is intentionally that of the master: pages of values are embedded as
 * "_embedded.workflowprocessmasters", which existing clients rely on.
 */
@RelNameDSpaceResource(WorkFlowProcessMasterRest.NAME)
public class WorkFlowProcessMasterValueResource extends DSpaceResource<WorkFlowProcessMasterValueRest> {

    public WorkFlowProcessMasterValueResource(WorkFlowProcessMasterValueRest data, Utils utils) {
        super(data, utils);
    }
}
