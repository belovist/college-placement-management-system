package com.placementcell.model;

public record StudentForm(
        String registrationNo,
        String fullName,
        String email,
        String phone,
        String department,
        double cgpa,
        int backlogs,
        String gender,
        String skills,
        String resumeUrl
) {
}
