package com.placementcell.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record ApplicationRecord(
        long id,
        long studentId,
        String studentName,
        long driveId,
        String driveTitle,
        String companyName,
        String appliedOn,
        String status,
        String interviewRound,
        String resultNotes
) {
    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", id);
        values.put("studentId", studentId);
        values.put("studentName", studentName);
        values.put("driveId", driveId);
        values.put("driveTitle", driveTitle);
        values.put("companyName", companyName);
        values.put("appliedOn", appliedOn);
        values.put("status", status);
        values.put("interviewRound", interviewRound);
        values.put("resultNotes", resultNotes);
        return values;
    }
}
