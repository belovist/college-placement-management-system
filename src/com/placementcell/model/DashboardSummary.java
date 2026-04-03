package com.placementcell.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record DashboardSummary(
        long totalStudents,
        long totalCompanies,
        long activeDrives,
        long totalApplications,
        long placedStudents
) {
    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("totalStudents", totalStudents);
        values.put("totalCompanies", totalCompanies);
        values.put("activeDrives", activeDrives);
        values.put("totalApplications", totalApplications);
        values.put("placedStudents", placedStudents);
        return values;
    }
}
