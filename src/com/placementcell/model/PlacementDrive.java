package com.placementcell.model;

import java.util.LinkedHashMap;
import java.util.Map;

public record PlacementDrive(
        long id,
        long companyId,
        String companyName,
        String title,
        String driveDate,
        int durationDays,
        String mode,
        String venue,
        String status
) {
    public Map<String, Object> toMap() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("id", id);
        values.put("companyId", companyId);
        values.put("companyName", companyName);
        values.put("title", title);
        values.put("driveDate", driveDate);
        values.put("durationDays", durationDays);
        values.put("mode", mode);
        values.put("venue", venue);
        values.put("status", status);
        return values;
    }
}
