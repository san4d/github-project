package xyz.sanfordtech.branch.profile_api;

import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_api.errors.ProfileNotFoundException;
import xyz.sanfordtech.branch.profile_api.errors.ProfileRateLimitReachedException;

public interface ProfileAdapter {
    /**
     * Looks up a git provider user profile by username.
     * 
     * @param username the username to look up
     * @return the user's profile information
     * @throws ProfileNotFoundException if the user doesn't exist
     * @throws ProfileRateLimitReachedException if provider rate limit is exceeded
     */
    ProfileDto lookupProfile(String username);
}
