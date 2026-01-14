package xyz.sanfordtech.branch.profile_api.errors;

import xyz.sanfordtech.branch.common_errors.ResourceNotFoundException;

public class ProfileNotFoundException extends ResourceNotFoundException {

    public ProfileNotFoundException(String message) {
        super("profile", message);
    }}
