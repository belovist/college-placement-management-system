package com.placementcell.model;

public record ApplicationForm(
        long studentId,
        long driveId,
        String status,
        String interviewRound,
        String resultNotes
) {
}
