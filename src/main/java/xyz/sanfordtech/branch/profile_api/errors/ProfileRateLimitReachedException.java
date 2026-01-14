package xyz.sanfordtech.branch.profile_api.errors;

import xyz.sanfordtech.branch.common_errors.RateLimitReachedException;

public class ProfileRateLimitReachedException extends RateLimitReachedException {

    public ProfileRateLimitReachedException() {
        super("profile");
    }}
