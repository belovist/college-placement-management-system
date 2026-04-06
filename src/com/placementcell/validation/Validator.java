package com.placementcell.validation;

import com.placementcell.exception.ValidationException;

public interface Validator<T> {
    void validate(T value) throws ValidationException;
}
