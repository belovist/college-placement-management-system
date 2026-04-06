package com.placementcell.validation;

import com.placementcell.exception.ValidationException;
import com.placementcell.model.DriveForm;

import java.util.Set;

public class DriveValidator extends AbstractValidator<DriveForm> {
    @Override
    public void validate(DriveForm form) throws ValidationException {
        if (form.companyId() <= 0) {
            throw new ValidationException("Select a valid company.");
        }
        requireText(form.title(), "Drive title");
        validateDriveDate(form.driveDate());
        validatePositive(form.durationDays(), "Duration");
        validateInSet(form.mode(), "Mode", Set.of("ON CAMPUS", "HYBRID", "ONLINE"));
        requireText(form.venue(), "Venue");
        validateInSet(form.status(), "Drive status", Set.of("OPEN", "SCHEDULED", "ACTIVE", "CLOSED"));
    }
}
