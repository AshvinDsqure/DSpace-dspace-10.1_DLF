/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

/**
 * Thrown when a {@link WorkFlowProcessMaster} name is empty or already used by another master.
 *
 * @author ashvinmajethiya
 */
public class WorkFlowProcessMasterNameException extends IllegalArgumentException {

    public WorkFlowProcessMasterNameException(String message) {
        super(message);
    }
}
