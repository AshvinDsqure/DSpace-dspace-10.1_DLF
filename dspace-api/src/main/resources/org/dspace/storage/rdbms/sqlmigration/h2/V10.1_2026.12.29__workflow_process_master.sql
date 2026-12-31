--
-- The contents of this file are subject to the license and copyright
-- detailed in the LICENSE and NOTICE files at the root of the source
-- tree and available online at
--
-- http://www.dspace.org/license/
--

-----------------------------------------------------------------------------------
-- Workflow process master lists and their values.
-- "IF NOT EXISTS" keeps the tables (and data) of a database carried over from 7.x.
-----------------------------------------------------------------------------------

CREATE TABLE IF NOT EXISTS workflowprocessmaster (
    uuid UUID NOT NULL PRIMARY KEY REFERENCES dspaceobject (uuid),
    workflowprocessmaster_lid INTEGER,
    mastername VARCHAR
);

CREATE TABLE IF NOT EXISTS workflowprocessmastervalue (
    uuid UUID NOT NULL PRIMARY KEY REFERENCES dspaceobject (uuid),
    workflowprocessmastervalue_id INTEGER,
    workflowprocessmaster_id UUID REFERENCES workflowprocessmaster (uuid),
    primaryvalue VARCHAR,
    secondaryvalue VARCHAR,
    isdelete BOOLEAN DEFAULT FALSE
);

CREATE INDEX IF NOT EXISTS workflowprocessmastervalue_master_idx
    ON workflowprocessmastervalue (workflowprocessmaster_id);
