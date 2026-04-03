package com.placementcell.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Company(
        long id,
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
    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", id);
        values.put("companyName", companyName);
        values.put("location", location);
        values.put("branch", branch);
        values.put("jobRole", jobRole);
        values.put("packageLpa", packageLpa);
        values.put("minCgpa", minCgpa);
        values.put("maxBacklogs", maxBacklogs);
        values.put("allowedGender", allowedGender);
        values.put("status", status);
        return values;
    }
}
