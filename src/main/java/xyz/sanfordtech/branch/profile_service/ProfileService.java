package xyz.sanfordtech.branch.profile_service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import xyz.sanfordtech.branch.profile_api.ProfileAdapter;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_api.errors.ProfileNotFoundException;
import xyz.sanfordtech.branch.profile_api.errors.ProfileRateLimitReachedException;

@Component
public class ProfileService {
    
    ProfileAdapter githubAdapter;

    public ProfileService(
        @Qualifier("githubProfileAdapter") ProfileAdapter githubAdapter
    ) {
        this.githubAdapter = githubAdapter;
    }

    /**
     * Looks up a user profile by username.
     * 
     * @param username the username to look up
     * @return the user's profile information
     * @throws ProfileNotFoundException if the user doesn't exist
     * @throws ProfileRateLimitReachedException if provider rate limit is exceeded
     */
    public ProfileDto lookupProfile(String username) {
        return githubAdapter.lookupProfile(username);
    }
}
