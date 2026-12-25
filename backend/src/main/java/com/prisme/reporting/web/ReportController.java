package com.prisme.reporting.web;

import com.prisme.identity.SecurityExpressions;
import com.prisme.reporting.application.ReportingService;
import com.prisme.reporting.application.ReportingService.ReportSummary;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Reporting")
class ReportController {

    private final ReportingService reportingService;

    ReportController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/summary")
    @PreAuthorize(SecurityExpressions.IS_HANDLER_OR_ADMIN)
    @Operation(summary = "Key figures of the dashboard")
    ReportSummary summary() {
        return reportingService.summary();
    }
}
