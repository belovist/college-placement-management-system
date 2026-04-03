package com.placementcell.model;

import java.util.List;

public record PlacementSnapshot(
        DashboardSummary summary,
        List<Student> students,
        List<Company> companies,
        List<PlacementDrive> drives,
        List<ApplicationRecord> applications
) {
}
