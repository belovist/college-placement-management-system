package com.placementcell.model;

import java.time.LocalDate;

public record DriveForm(
        long companyId,
        String title,
        LocalDate driveDate,
        int durationDays,
        String mode,
        String venue,
        String status
) {
}
