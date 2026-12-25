/**
 * Reporting: key figures for the dashboard, computed from a read model fed by the events of the claims and workflow
 * modules. Reporting queries never touch the tables of other modules.
 */
@ApplicationModule(displayName = "Reporting")
package com.prisme.reporting;

import org.springframework.modulith.ApplicationModule;
