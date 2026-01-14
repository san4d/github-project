package xyz.sanfordtech.branch.github_adapter;

import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClient.ResponseSpec;

import xyz.sanfordtech.branch.github_adapter.responses.GhUserRepoResponse;
import xyz.sanfordtech.branch.github_adapter.responses.GhUserResponse;
import xyz.sanfordtech.branch.profile_api.ProfileAdapter;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto;
import xyz.sanfordtech.branch.profile_api.dtos.ProfileDto.ProfileRepoDto;
import xyz.sanfordtech.branch.profile_api.errors.ProfileNotFoundException;
import xyz.sanfordtech.branch.profile_api.errors.ProfileRateLimitReachedException;

@Component("githubProfileAdapter")
public class GithubAdapter implements ProfileAdapter {

    private final RestClient client;

    public GithubAdapter(@Qualifier("githubRestClient") RestClient client) {
        this.client = client;
    }

    @Override
    @Cacheable("gh-profiles")
    public ProfileDto lookupProfile(String username) throws ProfileRateLimitReachedException, ProfileNotFoundException {
        GhUserResponse user = fetchUser(username);
        GhUserRepoResponse[] repos = fetchRepos(username);
        return mapToProfileDto(user, repos);
    }
    
    private GhUserResponse fetchUser(String username) 
            throws ProfileNotFoundException, ProfileRateLimitReachedException {
        return client.get()
            .uri("/users/{username}", username)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, exceptionsFromClientErrors(username))
            .body(GhUserResponse.class);
    }
   
    private GhUserRepoResponse[] fetchRepos(String username) 
            throws ProfileRateLimitReachedException {
        return client.get()
            .uri("/users/{username}/repos", username)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, exceptionsFromClientErrors(username))
            .body(GhUserRepoResponse[].class);
    }
    
    private static ResponseSpec.ErrorHandler exceptionsFromClientErrors(String username) {
        return (request, response) -> {
            if (response.getStatusCode().value() == 404) {
                throw new ProfileNotFoundException(username);
            }
            if (response.getStatusCode().value() == 403 || 
                response.getStatusCode().value() == 429) {
                throw new ProfileRateLimitReachedException();
            }
        };
    }

    protected static ProfileDto mapToProfileDto(GhUserResponse user, GhUserRepoResponse[] repos) {
        List<ProfileRepoDto> dtos = Arrays.stream(repos)
            .map((r)-> new ProfileRepoDto(r.name(), r.url()))
            .toList();

        return new ProfileDto(
            user.login(),
            user.name(),
            user.avatarUrl(),
            user.location(),
            user.email(),
            user.url(),
            user.createdAt(),
            dtos
        );
    }
}
