package com.tejait.report_service;

public class ReportResponse {

    private String reportName;
    private String status;

    public ReportResponse(String reportName, String status) {
        this.reportName = reportName;
        this.status = status;
    }

    public String getReportName() { return reportName; }
    public String getStatus() { return status; }
}
