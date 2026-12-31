/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.dspace.core.Constants;

/**
 * A single entry of a {@link WorkFlowProcessMaster} list. Entries are soft deleted.
 *
 * @author ashvinmajethiya
 */
@Entity
@Table(name = "workflowprocessmastervalue")
public class WorkFlowProcessMasterValue extends DSpaceObject implements DSpaceObjectLegacySupport {

    @Column(name = "workflowprocessmastervalue_id", insertable = false, updatable = false)
    private Integer legacyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workflowprocessmaster_id")
    private WorkFlowProcessMaster workflowprocessmaster;

    @Column(name = "primaryvalue")
    private String primaryvalue;

    @Column(name = "secondaryvalue")
    private String secondaryvalue;

    @Column(name = "isdelete")
    private Boolean isdelete = false;

    public WorkFlowProcessMaster getWorkflowprocessmaster() {
        return workflowprocessmaster;
    }

    public void setWorkflowprocessmaster(WorkFlowProcessMaster workflowprocessmaster) {
        this.workflowprocessmaster = workflowprocessmaster;
    }

    public String getPrimaryvalue() {
        return primaryvalue;
    }

    public void setPrimaryvalue(String primaryvalue) {
        this.primaryvalue = primaryvalue;
    }

    public String getSecondaryvalue() {
        return secondaryvalue;
    }

    public void setSecondaryvalue(String secondaryvalue) {
        this.secondaryvalue = secondaryvalue;
    }

    public Boolean getIsdelete() {
        return isdelete;
    }

    public void setIsdelete(Boolean isdelete) {
        this.isdelete = isdelete;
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
        return Constants.WORKFLOWPROCESSMASTERVALUE;
    }

    @Override
    public String getName() {
        return "workflowprocessmastervalue";
    }
}
