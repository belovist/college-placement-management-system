package com.placementcell.validation;

import com.placementcell.exception.ValidationException;
import com.placementcell.model.StudentForm;

public class StudentValidator extends AbstractValidator<StudentForm> {
    @Override
    public void validate(StudentForm form) throws ValidationException {
        requireText(form.registrationNo(), "Registration number");
        requireText(form.fullName(), "Full name");
        validateEmail(form.email(), "Email");
        validatePhoneNumber(form.phone());
        requireText(form.department(), "Department");
        validateRange(form.cgpa(), 0.0, 10.0, "CGPA");
        validateNonNegative(form.backlogs(), "Backlogs");
        requireText(form.gender(), "Gender");
        requireText(form.skills(), "Skills");
    }
}
