package com.placementcell.validation;

import com.placementcell.exception.ValidationException;
import com.placementcell.model.CompanyForm;

import java.util.Set;

public class CompanyValidator extends AbstractValidator<CompanyForm> {
    @Override
    public void validate(CompanyForm form) throws ValidationException {
        requireText(form.companyName(), "Company name");
        requireText(form.location(), "Location");
        requireText(form.jobRole(), "Job role");
        validatePositive(form.packageLpa(), "Package");
        validateRange(form.minCgpa(), 0.0, 10.0, "Minimum CGPA");
        validateNonNegative(form.maxBacklogs(), "Maximum backlogs");
        validateInSet(form.allowedGender(), "Allowed gender", Set.of("ANY", "FEMALE", "MALE"));
        validateInSet(form.status(), "Company status", Set.of("ACTIVE", "PAUSED", "CLOSED"));
    }
}
