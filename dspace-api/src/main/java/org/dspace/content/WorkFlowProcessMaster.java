/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import org.dspace.core.Constants;

/**
 * A named master list (for example "Priority" or "Workflow Status") whose entries are
 * {@link WorkFlowProcessMasterValue} objects.
 *
 * @author ashvinmajethiya
 */
@Entity
@Table(name = "workflowprocessmaster")
public class WorkFlowProcessMaster extends DSpaceObject implements DSpaceObjectLegacySupport {

    @Column(name = "workflowprocessmaster_lid", insertable = false, updatable = false)
    private Integer legacyId;

    @Column(name = "mastername")
    private String mastername;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "workflowprocessmaster", cascade = CascadeType.REMOVE)
    private List<WorkFlowProcessMasterValue> workflowprocessmastervalue = new ArrayList<>();

    public String getMastername() {
        return mastername;
    }

    public void setMastername(String mastername) {
        this.mastername = mastername;
    }

    public List<WorkFlowProcessMasterValue> getWorkflowprocessmastervalue() {
        return workflowprocessmastervalue;
    }

    public void setWorkflowprocessmastervalue(List<WorkFlowProcessMasterValue> workflowprocessmastervalue) {
        this.workflowprocessmastervalue = workflowprocessmastervalue;
    }

    public void setLegacyId(Integer legacyId) {
        this.legacyId = legacyId;
    }

    @Override
    public Integer getLegacyId() {
        return this.legacyId;
    }

    @Override
    public int getType() {
        return Constants.WORKFLOWPROCESSMASTER;
    }

    @Override
    public String getName() {
        return "workflowprocessmaster";
    }
}
