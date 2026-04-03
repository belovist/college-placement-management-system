package com.placementcell.model;

public record StudentEligibility(
        Student student,
        boolean eligible,
        String message
) {
}
