/**
 * The contents of this file are subject to the license and copyright
 * detailed in the LICENSE and NOTICE files at the root of the source
 * tree and available online at
 *
 * http://www.dspace.org/license/
 */
package org.dspace.content;

/**
 * Thrown when a {@link WorkFlowProcessMasterValue} has no primary value or master, or when its master
 * already has the same primary value.
 *
 * @author ashvinmajethiya
 */
public class WorkFlowProcessMasterValueException extends IllegalArgumentException {

    public WorkFlowProcessMasterValueException(String message) {
        super(message);
    }
}
