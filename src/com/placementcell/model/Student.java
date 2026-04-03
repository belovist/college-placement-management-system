package com.placementcell.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record Student(
        long id,
        String registrationNo,
        String fullName,
        String email,
        String phone,
        String department,
        double cgpa,
        int backlogs,
        String gender,
        String skills,
        String resumeUrl,
        String placementStatus
) {
    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", id);
        values.put("registrationNo", registrationNo);
        values.put("fullName", fullName);
        values.put("email", email);
        values.put("phone", phone);
        values.put("department", department);
        values.put("cgpa", cgpa);
        values.put("backlogs", backlogs);
        values.put("gender", gender);
        values.put("skills", skills);
        values.put("resumeUrl", resumeUrl);
        values.put("placementStatus", placementStatus);
        return values;
    }
}
