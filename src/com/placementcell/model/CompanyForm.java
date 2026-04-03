package com.placementcell.model;

public record CompanyForm(
        String companyName,
        String location,
        String branch,
        String jobRole,
        double packageLpa,
        double minCgpa,
        int maxBacklogs,
        String allowedGender,
        String status
) {
}
