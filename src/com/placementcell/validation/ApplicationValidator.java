package com.placementcell.validation;

import com.placementcell.exception.ValidationException;
import com.placementcell.model.ApplicationForm;

import java.util.Set;

public class ApplicationValidator extends AbstractValidator<ApplicationForm> {
    @Override
    public void validate(ApplicationForm form) throws ValidationException {
        if (form.studentId() <= 0) {
            throw new ValidationException("Select a valid student.");
        }
        if (form.driveId() <= 0) {
            throw new ValidationException("Select a valid placement drive.");
        }
        validateInSet(form.status(), "Application status", Set.of("APPLIED", "SHORTLISTED", "SELECTED", "REJECTED"));
        requireText(form.interviewRound(), "Current round");
    }
}
